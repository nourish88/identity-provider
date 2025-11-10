<#macro registrationLayout bodyClass="" displayInfo=false displayMessage=true displayRequiredFields=false displayWide=false showAnotherWayIfPresent=true>
<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN"  "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
<html xmlns="http://www.w3.org/1999/xhtml" class="${properties.kcHtmlClass!}">

<head>
<title>Jandarma  Uygulamasında Oturum Açın | JUGA</title>


<link href="${url.resourcesPath}/css/keycloak_themes_options/bootstrap.min.css" rel="stylesheet">
<script src="${url.resourcesPath}/css/keycloak_themes_options/jquery.min.js"></script>

<script src="${url.resourcesPath}/css/keycloak_themes_options/jquery-3.3.1.slim.min.js"></script>
<script src="${url.resourcesPath}/css/keycloak_themes_options/popper.min.js"></script>
<script src="${url.resourcesPath}/css/keycloak_themes_options/bootstrap413.min.js"></script>


<link href="${url.resourcesPath}/css/keycloak_themes_options/bootstrap400.min.css" rel="stylesheet">
<script src="${url.resourcesPath}/css/keycloak_themes_options/bootstrap400.min.js"></script>
<script src="${url.resourcesPath}/css/keycloak_themes_options/jquery-1.11.1.min.js"></script>



<link href="${url.resourcesPath}/css/keycloak_themes_options/custom-jkip.css" rel="stylesheet">


<style>
.button-password-toggle {
    display: none;
}
.login-block{
    background: #DE6262;  /* fallback for old browsers */
background: -webkit-linear-gradient(to bottom, #FFB88C, #DE6262);  /* Chrome 10-25, Safari 5.1-6 */
background: linear-gradient(to bottom, #ffffff, #e0e5ec); /* W3C, IE 10+/ Edge, Firefox 16+, Chrome 26+, Opera 12+, Safari 7+ */
float:left;
width:100%;
padding : 59px 0;
    background-size: cover;
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    margin-top: 150px;


}
.banner-sec{background-size:cover; min-height:500px;
border-radius: 0 10px 10px 0; padding:0;}



.container{background:#fff; border-radius: 10px; box-shadow:15px 20px 0px rgba(0,0,0,0.1);}
.carousel-inner{border-radius:0 10px 10px 0;}
.carousel-caption{text-align:left; left:5%;}
.login-sec{padding: 30px 30px; position:relative;}
.login-sec .copy-text{position:absolute; width:80%; bottom:20px; font-size:13px; text-align:center;}
.login-sec .copy-text i{color:#FEB58A;}
.login-sec .copy-text a{color:#E36262;}
.login-sec h2{margin-bottom:30px; font-weight:800; font-size:30px; color: #203e77;}
.login-sec h2:after{content:" "; width:100px; height:5px; background:#203e77; display:block; margin-top:20px; border-radius:3px; margin-left:auto;margin-right:auto}
.btn-login{background: #DE6262; color:#fff; font-weight:600;}
.banner-text{width:70%; position:absolute; bottom:40px; padding-left:20px;}
.banner-text h2{color:#fff; font-weight:600;}
.banner-text h2:after{content:" "; width:100px; height:5px; background:#FFF; display:block; margin-top:20px; border-radius:3px;}
.banner-text p{color:#fff;}

/* Identity Provider Button Styles */
#kc-social-providers {
    margin-top: 25px;
    padding-top: 20px;
}

#kc-social-providers a.btn-primary {
    background-color: #203e77;
    border-color: #203e77;
    color: #fff;
    transition: background-color 0.3s ease, border-color 0.3s ease;
}

#kc-social-providers a.btn-primary:hover,
#kc-social-providers a.btn-primary:focus {
    background-color: #1a3361;
    border-color: #1a3361;
    color: #fff;
}

#kc-social-providers a.btn-primary:active {
    background-color: #152a4f;
    border-color: #152a4f;
}
</style>


    <meta charset="utf-8">
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
    <meta name="robots" content="noindex, nofollow">

    <#if properties.meta?has_content>
        <#list properties.meta?split(' ') as meta>
            <meta name="${meta?split('==')[0]}" content="${meta?split('==')[1]}"/>
        </#list>
    </#if>
    <title>${msg("loginTitle",(realm.displayName!''))}</title>
   
   
	<link rel="shortcut icon" href="${url.resourcesPath}/img/juga_logo_icon.ico">
   
    <#if properties.scripts?has_content>
        <#list properties.scripts?split(' ') as script>
            <script src="${url.resourcesPath}/${script}" type="text/javascript"></script>
        </#list>
    </#if>
    <#if scripts??>
        <#list scripts as script>
            <script src="${script}" type="text/javascript"></script>
        </#list>
    </#if>
	
	<script type="text/javascript">
	$(document ).ready(function() {
    
	$('#kc-form-login label:first').text("Pbik");
	$('#otp').prop('maxlength', '10');
	$("#otp").inputmask("999999");
	});
	</script>

</head>



<section class="login-block">

<div class="col-12 d-flex justify-content-center" style="background-color:transparent;     position: absolute;">
<div class="row">
    <img src="${url.resourcesPath}/img/jandarma_logo.png" style="text-align:center; border-radius: 101px;
    box-shadow: 0px 0px 10px 5px #e7dada;   z-index: 1;   margin-top: -60px;">
    </div>
</div>





    <div class="container">
	<div class="row" style="margin-top:40px !important">
	<!-- <div class="col-md-4"> -->
	<!-- <img src="${url.resourcesPath}/img/juga_logo-07.png"/> -->
	<!-- </div> -->
		<div class="col-md-4 login-sec" style="margin-top:40px;">
		<img class="text-center"  src="${url.resourcesPath}/img/juga_logo-07.png" style="padding-left: 40px;
    margin-bottom: 30px;" />
		    <!-- <h2 class="text-center" style="font-family:JkipFont !important;">JUGA GİRİŞ KAPISI</h2> -->
					<#if realm.internationalizationEnabled  && locale.supported?size gt 1>
							
							
	<div class="dropdown">
  <button class="btn btn-secondary dropdown-toggle" type="button" id="dropdownMenuButton" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
        ${locale.current}
  </button>
  <div class="dropdown-menu" aria-labelledby="dropdownMenuButton">
    <#list locale.supported as l>
    <a class="dropdown-item" href="${l.url}"> ${l.label}</a>
</#list>
  </div>
</div>
						
							
							
							
							
					</#if>
					
					 <#if !(auth?has_content && auth.showUsername() && !auth.showResetCredentials())>
            <#if displayRequiredFields>
                <div class="${properties.kcContentWrapperClass!}">
                    <div class="${properties.kcLabelWrapperClass!} subtitle">
                        <span class="subtitle"><span class="required">*</span> ${msg("requiredFields")}</span>
                    </div>
                    <div class="col-md-10">
                        
						
                    </div>
                </div>
            <#else>
               
            </#if>
        <#else>
            <#if displayRequiredFields>
                <div class="${properties.kcContentWrapperClass!}">
                    <div class="${properties.kcLabelWrapperClass!} subtitle">
                        <span class="subtitle"><span class="required">*</span> ${msg("requiredFields")}</span>
                    </div>
                    <div class="col-md-10">
                        <#nested "show-username">
                        <div class="${properties.kcFormGroupClass!}">
                            <div id="kc-username">
                                <label id="kc-attempted-username">${auth.attemptedUsername}</label>
                                <a id="reset-login" href="${url.loginRestartFlowUrl}">
                                    <div class="kc-login-tooltip">
                                        <i class="${properties.kcResetFlowIcon!}"></i>
                                        <span class="kc-tooltip-text">${msg("restartLoginTooltip")}</span>
                                    </div>
                                </a>
                            </div>
                        </div>
                    </div>
                </div>
            <#else>
                <#nested "show-username">
                <div class="${properties.kcFormGroupClass!}">
                    <div id="kc-username">
                        <label id="kc-attempted-username">${auth.attemptedUsername}</label>
                        <a id="reset-login" href="${url.loginRestartFlowUrl}">
                            <div class="kc-login-tooltip">
                                <i class="${properties.kcResetFlowIcon!}"></i>
                                <span class="kc-tooltip-text">${msg("restartLoginTooltip")}</span>
                            </div>
                        </a>
                    </div>
                </div>
            </#if>
        </#if>
		
		 <#-- App-initiated actions should not see warning messages about the need to complete the action -->
          <#-- during login.                                                                               -->
          <#if displayMessage && message?has_content && (message.type != 'warning' || !isAppInitiatedAction??)>
              <div class="alert alert-${message.type}">
                  <#if message.type = 'success'><span class="${properties.kcFeedbackSuccessIcon!}"></span></#if>
                  <#if message.type = 'warning'><span class="${properties.kcFeedbackWarningIcon!}"></span></#if>
                  <#if message.type = 'error'><span class="${properties.kcFeedbackErrorIcon!}"></span></#if>
                  <#if message.type = 'info'><span class="${properties.kcFeedbackInfoIcon!}"></span></#if>
                  <span class="kc-feedback-text">${kcSanitize(message.summary)?no_esc}</span>
              </div>
          </#if>


		  
					
					
			
		     <#nested "form">

          <#if auth?has_content && auth.showTryAnotherWayLink() && showAnotherWayIfPresent>
          <form id="kc-select-try-another-way-form" action="${url.loginAction}" method="post" <#if displayWide>class="${properties.kcContentWrapperClass!}"</#if>>
              <div <#if displayWide>class="${properties.kcFormSocialAccountContentClass!} ${properties.kcFormSocialAccountClass!}"</#if>>
                  <div class="${properties.kcFormGroupClass!}">
                    <input type="hidden" name="tryAnotherWay" value="on" />
                    <a href="#" id="try-another-way" onclick="document.forms['kc-select-try-another-way-form'].submit();return false;">${msg("doTryAnotherWay")}</a>
                  </div>
              </div>
          </form>
          </#if>

          <#if displayInfo>
              <div id="kc-info" class="${properties.kcSignUpClass!}">
                  <div id="kc-info-wrapper" class="${properties.kcInfoAreaWrapperClass!}">
                      <#nested "info">
                  </div>
              </div>
          </#if>
		  
		  
		  
		  
<!-- <div class="copy-text">MEBS &#169; Yazılım Geliştirme Daire Başkanlığı</a></div> -->
		</div>
		<div class="col-md-8 banner-sec">
            <div id="carouselExampleIndicators" class="carousel slide" data-ride="carousel">
                 <ol class="carousel-indicators">
                    <li data-target="#carouselExampleIndicators" data-slide-to="0" class="active" style="background-color:transparent !important;"></li>
                    <!-- <li data-target="#carouselExampleIndicators" data-slide-to="1"></li> -->
                    <!-- <li data-target="#carouselExampleIndicators" data-slide-to="2"></li> -->
                  </ol>
            <div class="carousel-inner" role="listbox">
    <div class="carousel-item active">
      <img class="d-block img-fluid" src="${url.resourcesPath}/img/slider_1_01.jpg" alt="1 slide">
      <!-- <div class="carousel-caption d-none d-md-block"> -->
        <!-- <div class="banner-text"> -->
            <!-- <h2>This is Heaven</h2> -->
            <!-- <p>Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation</p> -->
        <!-- </div>	 -->
	 <!-- </div> -->
    </div>
    <!-- <div class="carousel-item"> -->
      <!-- <img class="d-block img-fluid" src="https://images.pexels.com/photos/7097/people-coffee-tea-meeting.jpg" alt="2 slide"> -->
      <!-- <div class="carousel-caption d-none d-md-block"> -->
        <!-- <div class="banner-text"> -->
            <!-- <h2>This is Heaven</h2> -->
            <!-- <p>Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation</p> -->
        <!-- </div>	 -->
    <!-- </div> -->
    <!-- </div> -->
    <!-- <div class="carousel-item"> -->
      <!-- <img class="d-block img-fluid" src="https://images.pexels.com/photos/7097/people-coffee-tea-meeting.jpg" alt="3 slide"> -->
      <!-- <div class="carousel-caption d-none d-md-block"> -->
        <!-- <div class="banner-text"> -->
            <!-- <h2>This is Heaven</h2> -->
            <!-- <p>Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation</p> -->
        <!-- </div>	 -->
    <!-- </div> -->
  </div>
            </div>	   
		    
		</div>
	</div>
</div></div>
</section>




</html>
</#macro>
