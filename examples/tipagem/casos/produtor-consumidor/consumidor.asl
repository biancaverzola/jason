!consumir(5).

+!consumir(0) <- .wait(200); .send(buffer, achieve, relatorio).
+!consumir(N)
   <- .wait(300);
      .send(buffer, achieve, get);
      !consumir(N - 1).

+item(X) <- .print("consumi ", X).
+vazio   <- .print("buffer vazio").
