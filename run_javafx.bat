@echo off
cd /d "c:\Users\Acer\Desktop\javapro\javaproject"
setlocal enabledelayedexpansion

set jfxBase=C:\Users\Acer\.m2\repository\org\openjfx\javafx-base\21.0.3\javafx-base-21.0.3-win.jar
set jfxControls=C:\Users\Acer\.m2\repository\org\openjfx\javafx-controls\21.0.3\javafx-controls-21.0.3-win.jar
set jfxGraphics=C:\Users\Acer\.m2\repository\org\openjfx\javafx-graphics\21.0.3\javafx-graphics-21.0.3-win.jar
set jfxFxml=C:\Users\Acer\.m2\repository\org\openjfx\javafx-fxml\21.0.3\javafx-fxml-21.0.3-win.jar
set cp=bin;lib\mysql-connector-j-9.3.0.jar;!jfxBase!;!jfxControls!;!jfxGraphics!;!jfxFxml!
set modulepath=!jfxBase!;!jfxControls!;!jfxGraphics!;!jfxFxml!

java -cp "!cp!" --module-path "!modulepath!" --add-modules javafx.controls,javafx.graphics,javafx.fxml,javafx.base RainwaterAppFX

endlocal
