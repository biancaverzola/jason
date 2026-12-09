pilha("10").
outro(j1, j2).
outro(j2, j1).

!comecar.
+!comecar : pilha(N) <- .send(j1, achieve, jogar(N)).

+!retirar(Q)[source(J)] : pilha(N)
   <- R = N - Q;
      -+pilha(R);
      .print(J, " retirou ", Q, ", restam ", R);
      !proximo(J, R).

+!proximo(J, 0) <- .print(J, " venceu"); .stopMAS.
+!proximo(J, R) : outro(J, O) <- .send(O, achieve, jogar(R)).

// com jason.typecheck.runtime.onfail = fail: jogada de tipo errado perde o jogo
-!kqml_received(S, achieve, C, _)[error(type_error), error_msg(M)]
   <- .print("jogada invalida de ", S, ": ", C, ". ", S, " perdeu.");
      .stopMAS.
