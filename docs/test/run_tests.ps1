$files = @("utils/backbone_20.txt", "utils/backbone_30.txt", "utils/backbone_50.txt", "utils/backbone_60.txt")

echo "==== RELATORIO TECNICO DE ESTRESSE COMPLETO ====" > resultados.txt

foreach ($file in $files) {
    if ($file -eq "utils/backbone_20.txt" -or $file -eq "utils/backbone_30.txt") {
        echo "Running $file with Option 1..."
        java TesteComparativo $file 1 >> resultados.txt
    } else {
        echo "## TESTE: $file | OPCAO: 1 -> JVM ABORTADA PREVIAMENTE (RISCO DE OUT-OF-MEMORY)" >> resultados.txt
    }
    
    echo "Running $file with Option 2..."
    java TesteComparativo $file 2 >> resultados.txt
    
    echo "Running $file with Option 3..."
    java TesteComparativo $file 3 >> resultados.txt

    echo "Running $file with Option 4..."
    java TesteComparativo $file 4 >> resultados.txt
}
