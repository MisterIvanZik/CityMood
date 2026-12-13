#!/usr/bin/env bash
set -e

ADB="$LOCALAPPDATA/Android/Sdk/platform-tools/adb.exe"
EMULATOR="$LOCALAPPDATA/Android/Sdk/emulator/emulator.exe"
AVD_NAME="Medium_Phone_API_37.0"
APP_ACTIVITY="com.esgi.citymood/.MainActivity"

case "$1" in
  emu)
    echo "Démarrage de l'émulateur $AVD_NAME..."
    "$EMULATOR" -avd "$AVD_NAME" -gpu host -no-audio -no-boot-anim >/dev/null 2>&1 &
    ;;
  run)
    echo "Compilation et lancement de CityMood..."
    ./gradlew installDebug
    "$ADB" shell am start -n "$APP_ACTIVITY"
    ;;
  logs)
    echo "Logs CityMood en direct (Ctrl+C pour arrêter) :"
    "$ADB" logcat -c
    "$ADB" logcat -s CityMoodAuth
    ;;
  *)
    echo "Utilisation :"
    echo "  ./dev.sh emu   -> Allumer l'émulateur"
    echo "  ./dev.sh run   -> Compiler, installer et ouvrir CityMood"
    echo "  ./dev.sh logs  -> Voir les logs CityMood en direct"
    ;;
esac
