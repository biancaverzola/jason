{ include("topologia.asl") }

saltos(12).

!iniciar.

+!iniciar : .my_name(n1) & saltos(S) <- !passar(S).
+!iniciar.

+!passar(0) <- .my_name(Eu); .print("token terminou em ", Eu); .stopMAS.

+!passar(T) : T > 0 & .my_name(Eu) & vizinho(Eu, P)
   <- M = T - 1;
      .send(P, achieve, passar(M)).
