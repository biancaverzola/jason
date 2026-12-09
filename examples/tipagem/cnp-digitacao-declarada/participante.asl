+cfp(Id, T)[source(I)] : preco(V) & V > 0
   <- .print("proponho ", V, " para ", T);
      .send(I, tell, proposta(Id, V)).

+cfp(Id, T)[source(I)]
   <- .send(I, tell, recusa(Id)).

+aceite(Id) <- .print("venci o contrato ", Id).
