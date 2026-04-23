 # renovate: datasource=github-releases depName=microsoft/ApplicationInsights-Java
ARG APP_INSIGHTS_AGENT_VERSION=3.7.6
FROM hmctspublic.azurecr.io/base/java:21-distroless

COPY lib/applicationinsights.json /opt/app/
COPY build/libs/mi-har-parser-utility.jar /opt/app/

EXPOSE 8000
CMD [ "mi-har-parser-utility.jar" ]
