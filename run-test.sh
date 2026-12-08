#!/bin/sh
set -eu
rm -rf build-test
mkdir -p build-test
javac -d build-test $(find src/main/java src/test/java -name '*.java')
java -cp build-test healthtech.email.AppointmentNotificationTest
