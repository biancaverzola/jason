leitura("alta").
escolha(roxo).
!ajustar.
+!ajustar : leitura(V) & escolha(C)
  <- +temperatura(forno, V);
     !levar(C).
+!levar(C) <- .print(C).
