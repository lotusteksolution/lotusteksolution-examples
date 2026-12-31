#!/bin/sh
# Writes a throwaway CA, server and client certificate to certs/ for local use only.
mvn -q test-compile exec:java -Dexec.classpathScope=test \
  -Dexec.mainClass=com.example.mtls.LocalCertificates
