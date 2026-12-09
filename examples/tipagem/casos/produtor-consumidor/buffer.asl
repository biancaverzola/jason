buffer([]).
capacidade(3).
maximo(0).

@put[atomic]
+!put(X)[source(P)] : buffer(B) & .length(B, N) & capacidade(C) & N < C
   <- .concat(B, [X], Novo);
      -+buffer(Novo);
      !registrar(N + 1);
      .send(P, tell, aceito(X)).

@cheio[atomic]
+!put(X)[source(P)] <- .send(P, tell, cheio(X)).

@get[atomic]
+!get[source(C)] : buffer([X | R])
   <- -+buffer(R);
      .send(C, tell, item(X)).

@vazio[atomic]
+!get[source(C)] <- .send(C, tell, vazio).

+!registrar(N) : maximo(M) & N > M <- -+maximo(N).
+!registrar(_).

+!relatorio : maximo(M) & capacidade(C)
   <- .print("ocupacao maxima: ", M, " (capacidade ", C, ")");
      .stopMAS.
