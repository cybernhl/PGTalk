rootProject.name = "PGTalk"

// Shadow projection: 1 Maven module = 1 Gradle subproject.
// Modules are added one at a time, bottom-up. See docs/HISTORY.md.
include(":modules:blade-core-auto")
include(":modules:wdcx-im-mq")
include(":modules:blade-starter-ehcache")
