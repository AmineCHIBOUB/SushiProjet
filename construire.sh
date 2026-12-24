#!/bin/sh
# compile les deux applications, lance les tests et produit ROOT.war et SushiAdmin.war dans build/
# usage : SERVLET_API=/chemin/servlet-api.jar ./construire.sh
set -e
cd "$(dirname "$0")"
: "${SERVLET_API:?indiquez le chemin de servlet-api.jar (dossier lib de Tomcat)}"
diff -r SushiApp/src/metier SushiAdmin/src/metier || { echo "Les deux copies de metier sont différentes"; exit 1; }
mkdir -p build/tests
javac -encoding UTF-8 --release 8 -Xlint:-options -d build/tests SushiApp/src/metier/*.java tests/metier/*.java
java -cp build/tests metier.RestaurantTest
for app in SushiApp SushiAdmin; do
	mkdir -p "build/$app/WEB-INF/classes"
	cp -r "$app/WebContent/." "build/$app/"
	javac -encoding UTF-8 --release 8 -Xlint:-options -cp "$SERVLET_API" -d "build/$app/WEB-INF/classes" $(find "$app/src" -name '*.java')
done
jar cf build/ROOT.war -C build/SushiApp .
jar cf build/SushiAdmin.war -C build/SushiAdmin .
