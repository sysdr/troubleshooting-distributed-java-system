#!/usr/bin/env bash
# Installs Eclipse Temurin JDK 17 and Apache Maven under ~/opt (no sudo).
set -euo pipefail
OPT="${HOME}/opt"
mkdir -p "${OPT}"
cd "${OPT}"

if [ ! -x "${OPT}/jdk-17/bin/java" ]; then
  echo "Downloading JDK 17..."
  curl -fsSL "https://api.adoptium.net/v3/binary/latest/17/ga/linux/x64/jdk/hotspot/normal/eclipse?project=jdk" -o jdk17.tar.gz
  rm -rf jdk-17.extract jdk-17
  mkdir -p jdk-17.extract
  tar -xzf jdk17.tar.gz -C jdk-17.extract
  mv jdk-17.extract/jdk-* jdk-17
  rm -rf jdk17.tar.gz jdk-17.extract
fi

if [ ! -x "${OPT}/apache-maven-3.9.6/bin/mvn" ]; then
  echo "Downloading Maven 3.9.6..."
  curl -fsSL "https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.tar.gz" -o maven.tar.gz
  tar -xzf maven.tar.gz
  rm -f maven.tar.gz
fi

export JAVA_HOME="${OPT}/jdk-17"
export PATH="${JAVA_HOME}/bin:${OPT}/apache-maven-3.9.6/bin:${PATH}"
java -version
mvn -version | head -2
echo "Done. Add to your shell profile if you want these tools everywhere:"
echo "  export JAVA_HOME=\"\${HOME}/opt/jdk-17\""
echo "  export PATH=\"\${JAVA_HOME}/bin:\${HOME}/opt/apache-maven-3.9.6/bin:\${PATH}\""
