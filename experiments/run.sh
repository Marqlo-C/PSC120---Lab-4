#!/bin/sh
# Compile the model and batch runner, then write experiments/out/<part>.csv.
# Usage: experiments/run.sh [runsPerSetting] [part]
# Parts: choosiness maxAttractiveness maxFrustration space population
set -e
runs=${1:-3}
part=${2:-choosiness}
root=$(cd "$(dirname "$0")/.." && pwd)
mason="$root/MASON.zip_expanded/MASON"
plus="$root/MASONplus9.1.zip_expanded/MASONplus9.1"
model="$root/kh-models-charts.zip_expanded/kh-models-charts"
jars="$mason/jfreechart-1.0.17.jar:$mason/jcommon-1.0.21.jar:$mason/itext-1.2.jar:$mason/jmf.jar"
out="$root/experiments/out"
mkdir -p "$out/classes"
javac -nowarn -Xlint:none -d "$out/classes" -cp "$jars" \
  -sourcepath "$root/experiments/src:$model/src:$plus/src:$mason/src" \
  "$root/experiments/src/khModel/BatchRunner.java" "$model/src/khModel/AgentsGUI.java"
cd "$out"
java -Djava.awt.headless=true -cp "$out/classes:$jars" khModel.BatchRunner "$part.csv" "$runs" "$part"
