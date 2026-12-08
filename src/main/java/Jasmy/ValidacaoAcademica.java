
package Jasmy;

import java.util.Map;
import java.util.List;

public class ValidacaoAcademica {

    private static final Map<String, List<String>> CLASSES_POR_NIVEL = Map.of(
        "Primário", List.of(
            "1ª Classe", "2ª Classe", "3ª Classe",
            "4ª Classe", "5ª Classe", "6ª Classe"
        ),
        "I Ciclo", List.of(
            "7ª Classe", "8ª Classe", "9ª Classe"
        ),
        "II Ciclo", List.of(
            "10ª Classe", "11ª Classe", "12ª Classe",
            "13ª Classe"
        )
    );

    public static void validar(String nivelEnsino, String classe) {

        if (nivelEnsino == null || classe == null) {
            throw new IllegalArgumentException(
                "O nível de ensino e a classe são obrigatórios!"
            );
        }

        List<String> classesPermitidas = CLASSES_POR_NIVEL.get(nivelEnsino);

        if (classesPermitidas == null ||
            !classesPermitidas.contains(classe)) {

            throw new IllegalArgumentException(
                "A classe " + classe +
                " não pertence ao nível de ensino " + nivelEnsino + "!"
            );
        }
    }
}
