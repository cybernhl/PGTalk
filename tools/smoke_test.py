#!/usr/bin/env python3
"""PGTalk smoke test: probe a running service over HTTP and report evidence.

Usage:
    python3 tools/smoke_test.py [base_url] [--nacos http://127.0.0.1:8848] [--service blade-swagger]

Default base_url is http://127.0.0.1:18000 (blade-swagger).
Exit code 0 only if /actuator/health returns 200. Other endpoints are
evidence: 401/403 (auth required) or 404 still prove the service is alive
and routing; connection errors are reported as DOWN.
No secrets are sent or printed; response bodies are truncated.
"""
import argparse
import json
import sys
import urllib.error
import urllib.request

ENDPOINTS = [
    ("GET", "/actuator/health", "Spring Boot actuator health"),
    ("GET", "/actuator/info", "actuator info"),
    ("GET", "/doc.html", "Knife4j aggregation UI"),
    ("GET", "/swagger-resources", "Knife4j aggregated resources"),
    ("GET", "/v2/api-docs", "Swagger 2 api-docs"),
    ("GET", "/", "root"),
]


def probe(base, method, path):
    req = urllib.request.Request(base.rstrip("/") + path, method=method)
    try:
        with urllib.request.urlopen(req, timeout=10) as resp:
            body = resp.read(600).decode("utf-8", "replace").replace("\n", " ")
            return resp.status, resp.headers.get_content_type(), body
    except urllib.error.HTTPError as e:
        body = e.read(600).decode("utf-8", "replace").replace("\n", " ")
        return e.code, e.headers.get_content_type() if e.headers else "", body
    except Exception as e:  # connection refused / timeout = service down
        return None, "", "%s: %s" % (type(e).__name__, e)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("base_url", nargs="?", default="http://127.0.0.1:18000")
    ap.add_argument("--nacos", default=None, help="Nacos base URL to check registration")
    ap.add_argument("--service", default="blade-swagger")
    ap.add_argument("--any", action="store_true", help="OK if any HTTP response (context up, health may be 503)")
    args = ap.parse_args()

    print("smoke target: %s" % args.base_url)
    health_ok = False
    any_ok = False
    for method, path, desc in ENDPOINTS:
        status, ctype, body = probe(args.base_url, method, path)
        print("%-4s %-22s -> %s (%s) %s | %s" % (
            method, path, status if status else "DOWN", ctype, desc, body[:200]))
        if status is not None:
            any_ok = True
        if path == "/actuator/health" and status == 200:
            health_ok = True

    if args.nacos:
        url = "%s/nacos/v1/ns/instance/list?serviceName=%s" % (
            args.nacos.rstrip("/"), args.service)
        status, _, body = probe("", "GET", url)
        print("NACOS instances %-14s -> %s | %s" % (args.service, status, body[:300]))

    ok = any_ok if args.any else health_ok
    print("SMOKE %s" % ("OK" if ok else "FAILED"))
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())
