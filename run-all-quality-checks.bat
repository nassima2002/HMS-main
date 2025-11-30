@echo off
chcp 65001 >nul
echo ========================================
echo    HMS - Vérifications Qualité
echo ========================================
echo.

REM
set SERVICES=facture-service  patient-service doctor-service rendezvous-service

for %%S in (%SERVICES%) do (
    echo.
    echo ========================================
    echo 📦 Service: %%S
    echo ========================================

    if exist %%S (
        cd %%S

        echo [1/5] 🔍 Checkstyle...
        call mvn checkstyle:check
        if errorlevel 1 (
            echo ❌ Checkstyle échoué pour %%S
        ) else (
            echo ✅ Checkstyle OK
        )

        echo.
        echo [2/5] 🧪 Tests Unitaires...
        call mvn test
        if errorlevel 1 (
            echo ❌ Tests unitaires échoués pour %%S
        ) else (
            echo ✅ Tests unitaires OK
        )

        echo.
        echo [3/5] 🔗 Tests d'Intégration...
        call mvn verify
        if errorlevel 1 (
            echo ❌ Tests d'intégration échoués pour %%S
        ) else (
            echo ✅ Tests d'intégration OK
        )

        echo.
        echo [4/5] 📊 Rapport JaCoCo...
        call mvn jacoco:report

        echo.
        echo [5/5] 📄 Génération site...
        call mvn site

        cd ..
    ) else (
        echo ⚠️  Le dossier %%S n'existe pas!
    )
)

echo.
echo ========================================
echo    ✅ VÉRIFICATIONS TERMINÉES
echo ========================================
echo.
echo 📊 Rapports générés dans chaque service:
echo    - Checkstyle: target/site/checkstyle.html
echo    - Tests: target/site/surefire-report.html
echo    - Couverture: target/site/jacoco/index.html
echo.

REM Ouvrir automatiquement un rapport (exemple)
echo Voulez-vous ouvrir les rapports de couverture? (O/N)
set /p choice=
if /i "%choice%"=="O" (
    for %%S in (%SERVICES%) do (
        if exist %%S\target\site\jacoco\index.html (
            start %%S\target\site\jacoco\index.html
        )
    )
)

pause