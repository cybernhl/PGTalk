#!/usr/bin/env python3
"""Generate .github/workflows/run-services.yml for one batch from tools/services.json.
Usage: python3 tools/gen_run_workflow.py batch1-ops
Mock-first: real service containers (nacos/redis/mysql/rabbitmq/mongo),
dummy credentials, sentinel/boot-admin mocked off. Evidence per module
pushed to ci-run-<module> branch."""
import json, sys
batch = sys.argv[1]
apps = [a for a in json.load(open('tools/services.json')) if a['batch'] == batch or a['module'] in batch.split(',')]
include = "\n".join(
    "          - module: %s\n            port: %s\n            extra: \"%s\"" % (
        a['module'], a['port'], " ".join(a.get('extraArgs', []))) for a in apps)
yml = """name: run-services-%s

on:
  push:
    branches: [master]
    paths:
      - ".github/workflows/run-services.yml"
      - "tools/services.json"
      - "tools/smoke_test.py"
      - "modules/**/build.gradle.kts"
      - "build.gradle.kts"
      - "db/**"
  workflow_dispatch:

permissions:
  contents: write

jobs:
  run:
    runs-on: ubuntu-latest
    strategy:
      fail-fast: false
      matrix:
        include:
%s
    services:
      nacos:
        image: nacos/nacos-server:v2.0.3
        env: {MODE: standalone, JVM_XMS: 512m, JVM_XMX: 512m, JVM_XMN: 256m}
        ports: ["8848:8848", "9848:9848"]
      redis:
        image: redis:6-alpine
        ports: ["6379:6379"]
      rabbitmq:
        image: rabbitmq:3-alpine
        ports: ["5672:5672"]
      mongo:
        image: mongo:4.4
        ports: ["27017:27017"]
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        id: jdk17
        with: {distribution: temurin, java-version: "17"}
      - uses: actions/cache@v4
        with:
          path: |
            ~/.mariadb4j
            ~/.gradle/caches
          key: mariadb4j-${{ runner.os }}
      - name: MariaDB4j embedded MariaDB (Sit mariadb4j-intellij-plugin CLI)
        run: |
          git clone --depth 1 https://github.com/cybernhl/mariadb4j-intellij-plugin /tmp/mariadb4j
          cd /tmp/mariadb4j && ./gradlew :mariadb4j-cli:installDist --console=plain -q
          CLI=/tmp/mariadb4j/mariadb4j-cli/build/install/mariadb4j-cli/bin/mariadb4j-cli
          cd $GITHUB_WORKSPACE
          JAVA_HOME=${{ steps.jdk17.outputs.path }} $CLI load db/schema-bladex.sql --keep-running --port 3307 --db pgtalk --data-dir .mariadb4j/data > mariadb.log 2>&1 &
          echo $! > mariadb.pid
          for i in $(seq 1 90); do
            if (echo > /dev/tcp/127.0.0.1/3307) 2>/dev/null; then echo "mariadb4j up"; break; fi
            sleep 3
          done
          tail -20 mariadb.log || true
      - uses: actions/setup-java@v4
        with: {distribution: temurin, java-version: "8"}
      - uses: gradle/actions/setup-gradle@v4
        with: {gradle-version: "7.6.4"}
      - name: Wait for Nacos
        run: |
          for i in $(seq 1 60); do
            if curl -sf http://127.0.0.1:8848/nacos/actuator/health; then echo; echo nacos up; exit 0; fi
            sleep 3
          done
          echo "nacos did not come up"; exit 1
      - name: Run ${{ matrix.module }} and smoke
        run: |
          ARGS="--server.port=${{ matrix.port }}"
          ARGS="$ARGS --spring.cloud.nacos.config.server-addr=127.0.0.1:8848 --spring.cloud.nacos.discovery.server-addr=127.0.0.1:8848"
          ARGS="$ARGS --spring.cloud.sentinel.transport.dashboard=127.0.0.1:8719 --spring.boot.admin.client.enabled=false"
          ARGS="$ARGS --management.endpoints.web.exposure.include=health,info --management.endpoint.health.show-details=always"
          ARGS="$ARGS --spring.datasource.url=jdbc:mysql://127.0.0.1:3307/pgtalk?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&characterEncoding=utf8"
          ARGS="$ARGS --spring.datasource.username=root --spring.datasource.password="
          ARGS="$ARGS --spring.redis.host=127.0.0.1 --spring.redis.port=6379 --spring.redis.password="
          ARGS="$ARGS --spring.rabbitmq.host=127.0.0.1 --spring.rabbitmq.port=5672 --spring.rabbitmq.username=guest --spring.rabbitmq.password=guest"
          ARGS="$ARGS --spring.data.mongodb.uri=mongodb://127.0.0.1:27017/pgtalk"
          ARGS="$ARGS --spring.dynamic.tp.enabled=true --spring.dynamic.tp.executors[0].thread-pool-name=asyncTaskExecutor --spring.dynamic.tp.executors[0].core-pool-size=2 --spring.dynamic.tp.executors[0].maximum-pool-size=4 --spring.dynamic.tp.executors[0].queue-capacity=100"
          ARGS="$ARGS --blade.lock.enabled=true --blade.lock.address=redis://127.0.0.1:6379"
          ARGS="$ARGS --spring.zipkin.base-url=http://127.0.0.1:9411 --spring.zipkin.enabled=false"
          gradle :modules:${{ matrix.module }}:dependencyInsight --dependency org.springframework.boot:spring-boot --configuration runtimeClasspath --console=plain > deps.txt 2>&1 || true
          gradle :modules:${{ matrix.module }}:runApp --console=plain --args="$ARGS ${{ matrix.extra }}" > run.log 2>&1 &
          echo $! > run.pid
          ok=""
          for i in $(seq 1 40); do
            code=$(curl -s -o /dev/null -w "%%{http_code}" http://127.0.0.1:${{ matrix.port }}/actuator/health || true)
            echo "probe $i health=$code"
            if [ "$code" != "000" ]; then ok=1; break; fi
            if ! kill -0 $(cat run.pid) 2>/dev/null; then echo "process exited early"; break; fi
            sleep 5
          done
          python3 tools/smoke_test.py http://127.0.0.1:${{ matrix.port }} --any --nacos http://127.0.0.1:8848 --service ${{ matrix.module }} | tee smoke.log || true
          grep -E "Started .*Application|started on port|register finished" run.log | tail -5 > started.txt || true
          cat started.txt
          echo "module=${{ matrix.module }} http_probe_ok=$ok" > result.txt
          grep -E "SMOKE" smoke.log >> result.txt || true
          kill $(cat run.pid) 2>/dev/null || true
          sleep 3
          if [ -z "$ok" ]; then echo "RUN FAILED ${{ matrix.module }}"; tail -80 run.log; exit 1; fi
          echo "RUN PROOF OK ${{ matrix.module }}"
      - name: Publish evidence
        if: always()
        run: |
          git config user.name "github-actions[bot]"
          git config user.email "github-actions[bot]@users.noreply.github.com"
          git checkout --orphan ci-run-${{ matrix.module }}
          git rm -rf . >/dev/null 2>&1 || true
          for f in run.log smoke.log result.txt started.txt deps.txt mariadb.log; do mv $f $f.txt 2>/dev/null || echo "missing $f" > $f.txt; done
          git add *.txt
          git commit -m "ci run evidence ${{ matrix.module }} ${{ github.sha }}"
          git push -f origin ci-run-${{ matrix.module }}
""" % (batch, include)
open('.github/workflows/run-services.yml', 'w').write(yml)
print(batch, [a['module'] for a in apps])
