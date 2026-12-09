participantes([p1, p2, p3]).

!iniciar(1, transporte).

+!iniciar(Id, T) : participantes(L)
   <- .print("chamada ", Id, " para ", T);
      .send(L, tell, cfp(Id, T));
      .wait(800);
      !decidir(Id).

+!decidir(Id)
   <- .findall(oferta(V, A), proposta(Id, V)[source(A)], Ofertas);
      .print("ofertas: ", Ofertas);
      .min(Ofertas, oferta(Melhor, Vencedor));
      .print("vencedor: ", Vencedor, " com preco ", Melhor);
      .send(Vencedor, tell, aceite(Id));
      .wait(200);
      .stopMAS.
