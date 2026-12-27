// MOCK STUB ONLY: signature stubs for proprietary bank SDK classes
// (com.ctbc.bank posapi/newposapi, com.dxc.epos client) that are not in any
// public repository. Lets blocked modules compile/run for understanding;
// does NOT implement real bank crypto/payment. Replace with real jars in a
// private repo for production.
plugins { `java-library` }
group = "org.springblade.mock"
version = "0.0.1-MOCK"
java { sourceCompatibility = JavaVersion.VERSION_1_8; targetCompatibility = JavaVersion.VERSION_1_8 }
