# compilation et tests
FROM tomcat:9-jdk17-temurin AS construction
WORKDIR /projet
COPY . .
RUN SERVLET_API=/usr/local/tomcat/lib/servlet-api.jar sh construire.sh

FROM tomcat:9-jre17-temurin
RUN useradd --system --no-create-home sushi \
	&& mkdir /donnees && chown -R sushi /donnees /usr/local/tomcat/webapps /usr/local/tomcat/work /usr/local/tomcat/temp /usr/local/tomcat/logs /usr/local/tomcat/conf
COPY --from=construction --chown=sushi /projet/build/ROOT.war /projet/build/SushiAdmin.war /usr/local/tomcat/webapps/
ENV SUSHI_DATA=/donnees JAVA_OPTS="-Xmx256m"
USER sushi
EXPOSE 8080
