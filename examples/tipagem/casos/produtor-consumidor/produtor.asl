!produzir(1).

+!produzir(I) : I > 6.
+!produzir(I)
   <- .send(buffer, achieve, put(I));
      .wait(30);
      !produzir(I + 1).

+cheio(X) <- .print("buffer cheio, ", X, " perdido").
+aceito(X) <- .print("buffer aceitou ", X).
