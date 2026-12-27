rootProject.name = "PGTalk"

// Shadow projection: 1 Maven module = 1 Gradle subproject.
// Modules added bottom-up by tools/generate_shadow.py; see docs/HISTORY.md.
include(":modules:blade-core-auto")
include(":modules:blade-core-launch")
include(":modules:blade-starter-ehcache")
include(":modules:blade-starter-jwt")
include(":modules:blade-starter-metrics")
include(":modules:blade-starter-ribbon")
include(":modules:wdcx-im-mq")
