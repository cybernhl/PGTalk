var referrer;
var userId = 0;
var canDown = false;
$(function(){
	init();
	referrer = getQueryString("referrer");
});

/***
 * 初始化
 * @returns
 */
function init(){
	$('#myModal').on('show.bs.modal',centerModals);
	//页面大小变化是仍然保证模态框水平垂直居中
	$(window).on('resize', centerModals);
}

/***
 * 获取地址后参数
 * @param name
 * @returns
 */
function getQueryString(name) {  
    var reg = new RegExp("(^|&)" + name + "=([^&]*)(&|$)", "i");  
    var r = window.location.search.substr(1).match(reg);  
    if (r != null) return unescape(r[2]);  
    return null;  
}

/***
 * 显示登录弹窗
 * @returns
 */
function showlogin(){
	$('#myModal').modal();
}

/***
 * 弹窗垂直居中
 * @returns
 */
function centerModals(){
	$("#myModal").each(function(i){
		var $clone = $(this).clone().css("display","block").appendTo('body');
		var top = Math.round(($clone.height()- $clone.find('.modal-content').height())/2);
		top = top > 0 ? top : 0;
		$clone.remove();  
		$(this).find('.modal-content').css("margin-top", top);
	});
}

/***
 * 跳转注册界面
 * @returns
 */
function goRegistered(){
	window.location.href = 'registered.jsp?referrer='+referrer;
}

/***
 * 登录方法
 * @returns
 */
function login(){
	var username = $("#username").val();
	var password = $("#password").val();
	if(username=="" || password==""){
		$("#tip").html("用户名或密码不能为空");
		return;
	}
	$.ajax({
		 url:$ctx+"/user/login",
		 type:'POST',
		 dataType:"json",
		 data:{password:password,username:username},
		 success:function(json){
			 if(json.code==1){
				 canDown = true;
				 $("#tip").html("");
				 userId = json.data.info;
				 $("#loginbtn").hide();
				 $("#myModal").modal("hide");
			 }else{
				 $("#tip").html("用户名或密码错误"); 
			 }
		 }
	 });
	
}

/***
 * 下载
 * @param val
 * @returns
 */
function downloadApp(val){
	if(canDown){
		if(val==1){
			window.location.href='../file/test.apk';
		}else{
			window.location.href='../file/test.apk';
		}
	}else{
		showlogin();
	}
}
