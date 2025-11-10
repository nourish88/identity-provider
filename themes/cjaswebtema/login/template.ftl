<#import "components/document.ftl" as document>
<#import "components/layout/alerts.ftl" as alerts>
<#import "components/layout/another-way.ftl" as anotherWay>
<#import "components/layout/card.ftl" as card>
<#import "components/layout/card-footer.ftl" as cardFooter>
<#import "components/layout/card-header.ftl" as cardHeader>
<#import "components/layout/card-main.ftl" as cardMain>
<#import "components/layout/container.ftl" as container>
<#import "components/layout/locales.ftl" as locales>
<#import "components/layout/nav.ftl" as nav>
<#import "components/layout/required-fields.ftl" as requiredFields>
<#import "components/layout/title.ftl" as title>
<#import "components/layout/subtitle.ftl" as subtitle>
<#import "components/layout/username.ftl" as username>

<#macro
  registrationLayout
  displayInfo=false
  displayMessage=true
  displayRequiredFields=false
  showAnotherWayIfPresent=true
>
  <html>
    <head>
      <@document.kw />
    </head>
    <body>
      <@container.kw>
          <div class="p-4 py-6 text-white flex-shrink-0 flex flex-col items-center justify-evenly">
            <div class="my-3 text-4xl font-bold tracking-wider text-center">
              <img src="${url.resourcesPath}/dist/mrlogo.png" />
            </div>
          </div>
          <div class="p-5 flex-1">
            <@card.kw>
              <div style="display: flex;justify-content: center;"><img src="${url.resourcesPath}/dist/header.png" /></div>
              <@cardMain.kw>
                <#if displayMessage && message?has_content && (message.type != "warning" || !isAppInitiatedAction??)>
                  <@alerts.kw />
                </#if>
                <#nested "form">
                <#if displayRequiredFields>
                  <@requiredFields.kw />
                </#if>
                <#if auth?has_content && auth.showTryAnotherWayLink() && showAnotherWayIfPresent>
                  <@anotherWay.kw />
                </#if>
              </@cardMain.kw>
              <#if displayInfo>
                <@cardFooter.kw>
                  <#nested "info">
                </@cardFooter.kw>
              </#if>
            </@card.kw>
          </div>
        <@nav.kw>
          <#nested "nav">
          <#if realm.internationalizationEnabled && locale.supported?size gt 1>
            <@locales.kw />
          </#if>
        </@nav.kw>
      </@container.kw>
    </body>
  </html>
</#macro>
