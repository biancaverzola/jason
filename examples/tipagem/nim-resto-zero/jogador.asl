// caso contrário, deixa um múltiplo de 4 para o adversário
+!jogar(N)
   <- X = N mod 4;
      .send(juiz, achieve, retirar(X)).
