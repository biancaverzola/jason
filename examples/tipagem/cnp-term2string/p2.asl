preco(30).
+cfp(Id, T)[source(I)] : preco(V) & V > 0
   <- .term2string(V, S);
      .print("proponho ", S, " para ", T);
      .send(I, tell, proposta(Id, S)).
+aceite(Id) <- .print("venci o contrato ", Id).
