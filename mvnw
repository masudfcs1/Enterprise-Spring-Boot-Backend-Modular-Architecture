#!/bin/sh
# Licensed to the Apache Software Foundation (ASF) under one
# or more contributor license agreements.  See the NOTICE file
# distributed with this work for additional information
# regarding copyright ownership.  The ASF licenses this file
# to you under the Apache License, Version 2.0 (the
# "License"); you may not use this file except in compliance
# with the License.  You may obtain a copy of the License at
#
#   http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing,
# software distributed under the License is distributed on an
# "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
# KIND, either express or implied.  See the License for the
# specific language governing permissions and limitations
# under the License.
set -eu

BASE_DIR="$(cd "$(dirname "$0")" && pwd)"
MAVEN_WRAPPER_PROPS="$BASE_DIR/.mvn/wrapper/maven-wrapper.properties"

if [ ! -f "$MAVEN_WRAPPER_PROPS" ]; then
  echo "Missing $MAVEN_WRAPPER_PROPS" >&2
  exit 1
fi

DIST_URL="$(grep '^distributionUrl=' "$MAVEN_WRAPPER_PROPS" | cut -d'=' -f2-)"
DIST_NAME="$(basename "$DIST_URL" .zip)"
MAVEN_FOLDER="${DIST_NAME%-bin}"
WRAPPER_HOME="${MAVEN_USER_HOME:-$HOME/.m2}/wrapper/dists/$DIST_NAME"
MVN_BIN="$WRAPPER_HOME/$MAVEN_FOLDER/bin/mvn"

if [ ! -x "$MVN_BIN" ]; then
  mkdir -p "$WRAPPER_HOME"
  TMP_ZIP="$WRAPPER_HOME/$DIST_NAME.zip"
  if command -v curl >/dev/null 2>&1; then
    curl -fsSL "$DIST_URL" -o "$TMP_ZIP"
  elif command -v wget >/dev/null 2>&1; then
    wget -q "$DIST_URL" -O "$TMP_ZIP"
  else
    echo "Neither curl nor wget is available to download Maven." >&2
    exit 1
  fi
  unzip -q "$TMP_ZIP" -d "$WRAPPER_HOME"
  rm -f "$TMP_ZIP"
  chmod +x "$MVN_BIN"
fi

exec "$MVN_BIN" "$@"
