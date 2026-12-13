#!/usr/bin/env bash
set -e

ADB="$LOCALAPPDATA/Android/Sdk/platform-tools/adb.exe"
EMULATOR="$LOCALAPPDATA/Android/Sdk/emulator/emulator.exe"
AVD_NAME="Medium_Phone_API_37.0"
APP_ID="com.esgi.citymood"
APP_ACTIVITY="$APP_ID/.MainActivity"
APK_PATH="app/build/outputs/apk/debug/app-debug.apk"

start_emulator_if_needed() {
  if "$ADB" devices | grep -q "emulator-"; then
    echo "Émulateur déjà allumé."
    return
  fi

  echo "Démarrage léger de $AVD_NAME (2 Go RAM, 2 cœurs)..."
  "$EMULATOR" -avd "$AVD_NAME" \
    -memory 2048 \
    -cores 2 \
    -gpu auto \
    -no-audio \
    -no-boot-anim \
    -no-snapshot-save >/dev/null 2>&1 &

  echo "Attente du démarrage d'Android..."
  "$ADB" wait-for-device
  while [ "$("$ADB" shell getprop sys.boot_completed | tr -d '\r')" != "1" ]; do
    sleep 2
  done
  "$ADB" emu geo fix 2.3522 48.8566 >/dev/null 2>&1 || true
  echo "Émulateur prêt (GPS réglé sur Paris)."
}

case "$1" in
  go)
    echo "1/3 Compilation de l'APK..."
    ./gradlew assembleDebug --no-daemon
    echo "2/3 Vérification de l'émulateur..."
    start_emulator_if_needed
    echo "3/3 Installation et lancement de CityMood..."
    "$ADB" install -r "$APK_PATH"
    "$ADB" shell pm grant "$APP_ID" android.permission.ACCESS_FINE_LOCATION >/dev/null 2>&1 || true
    "$ADB" shell pm grant "$APP_ID" android.permission.ACCESS_COARSE_LOCATION >/dev/null 2>&1 || true
    "$ADB" shell am start -n "$APP_ACTIVITY"
    echo "CityMood est lancé !"
    ;;
  stop)
    echo "Fermeture de l'émulateur et de Gradle..."
    "$ADB" emu kill >/dev/null 2>&1 || true
    ./gradlew --stop >/dev/null 2>&1 || true
    echo "RAM libérée."
    ;;
  logs)
    echo "Logs CityMood en direct (Ctrl+C pour arrêter) :"
    "$ADB" logcat -c
    "$ADB" logcat -s CityMoodAuth
    ;;
  *)
    echo "Commandes simples :"
    echo "  bash dev.sh go    -> Compile (léger), lance l'émulateur léger (2 Go), installe et ouvre CityMood"
    echo "  bash dev.sh stop  -> Coupe l'émulateur + Gradle pour libérer la RAM"
    echo "  bash dev.sh logs  -> Voir les logs CityMood"
    ;;
esac
