!leiloar(vaso, [l1, l2, l3]).

+!leiloar(I, Ps)
   <- !coletar(I, Ps);
      .findall(o(V, P), oferta(V, P), L);
      .print("lances: ", L);
      .max(L, o(Maior, Vencedor));
      .print(I, " vendido para ", Vencedor, " por ", Maior);
      .stopMAS.

+!coletar(_, []).
+!coletar(I, [P | R])
   <- .send(P, askOne, lance(I, _), lance(I, V));
      +oferta(V, P);
      !coletar(I, R).
