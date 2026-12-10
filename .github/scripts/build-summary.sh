#!/usr/bin/env bash
# Prints a Markdown summary of the build (line coverage per package + Checkstyle warnings).
# Used by the CI to fill the job summary page; can also be run locally after "mvn verify".
set -u

CSV="target/site/jacoco/jacoco.csv"
CHECKSTYLE="target/checkstyle-result.xml"
MINIMUM=80

echo "## Couverture des lignes (JaCoCo)"
echo
if [ -f "$CSV" ]; then
    # jacoco.csv columns: GROUP,PACKAGE,CLASS,...,LINE_MISSED (8),LINE_COVERED (9),...
    awk -F, -v min="$MINIMUM" '
        NR > 1 {
            missed[$2] += $8; covered[$2] += $9
            totalMissed += $8; totalCovered += $9
        }
        function pct(c, m) { return (c + m) == 0 ? 0 : 100 * c / (c + m) }
        END {
            print "| Paquetage | Lignes couvertes | % |"
            print "|---|---:|---:|"
            for (p in missed) {
                printf "| `%s` | %d / %d | %.1f %% |\n", p, covered[p], covered[p] + missed[p], pct(covered[p], missed[p])
            }
            total = pct(totalCovered, totalMissed)
            printf "| **Total** | **%d / %d** | **%.1f %%** |\n", totalCovered, totalCovered + totalMissed, total
            print ""
            if (total >= min) {
                printf "Seuil de %d %% atteint.\n", min
            } else {
                printf "Seuil de %d %% **non atteint**.\n", min
            }
        }' "$CSV"
else
    echo "Pas de rapport JaCoCo (la compilation ou les tests ont échoué avant)."
fi

echo
echo "## Style du code (Checkstyle)"
echo
if [ -f "$CHECKSTYLE" ]; then
    COUNT=$(grep -c "<error " "$CHECKSTYLE" || true)
    echo "$COUNT avertissement(s). Détail dans les logs de l'étape Maven (lignes \`[WARN]\`)."
else
    echo "Pas de rapport Checkstyle."
fi
