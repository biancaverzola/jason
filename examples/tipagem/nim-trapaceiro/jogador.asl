// quando restam múltiplos de 4, não há jogada vencedora: retira 1
+!jogar(N) : N mod 4 == 0 <- .send(juiz, achieve, retirar(1)).

// caso contrário, deixa um múltiplo de 4 para o adversário
+!jogar(N)
   <- X = N mod 4;
      .send(juiz, achieve, retirar(X)).
