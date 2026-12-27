package com.dxc.epos.api;
/** MOCK STUB - not the real DXC/Sinopac SDK. post/query never call network. */
public class ApiClient {
    private String mid = "", tid = "", oid = "", pan = "", transCode = "", transMode = "", transAmt = "";
    public void clear() {}
    public void setMid(String v) { mid = v; } public void setTid(String v) { tid = v; }
    public void setOid(String v) { oid = v; } public void setTransCode(String v) { transCode = v; }
    public void setExpireDate(String v) {} public void setPan(String v) { pan = v; }
    public void setMemberId(String v) {} public void setCvv2(String v) {} public void setCvv(String v) {}
    public void setTransMode(String v) { transMode = v; } public void setTransAmt(String v) { transAmt = v; }
    public void setCustomerIp(String v) {} public void setDoname(String v) {}
    public void setSecurityId(String v) {} public void setFrontendUrl(String v) {}
    public void setDebug(boolean v) {} public void setApproveCode(String v) {}
    public int post() { return 1; } public int postCup() { return 1; } public int query() { return 1; }
    public String getHtml() { return "<html>MOCK</html>"; }
    public String getResponseCode() { return "00"; } public String getResponseMsg() { return "MOCK"; }
    public String getApproveCode() { return "MOCK"; } public String getMid() { return mid; }
    public String getTid() { return tid; } public String getPan() { return pan; }
    public String getOid() { return oid; } public String getSecureStatus() { return "0"; }
    public String getTransCode() { return transCode; } public String getTransMode() { return transMode; }
    public String getTransAmt() { return transAmt; } public String getTransDate() { return ""; }
    public String getTransTime() { return ""; } public String getExecute() { return ""; } public String getRequestDate() { return ""; } public String getRequestAmt() { return ""; }
}
