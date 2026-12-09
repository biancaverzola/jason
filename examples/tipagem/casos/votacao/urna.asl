candidatos([beto, carla, davi]).

!apurar.

+!apurar : candidatos(Cs)
   <- .wait(600);
      for (.member(C, Cs)) {
          .findall(A, voto(C)[source(A)], Votos);
          .length(Votos, N);
          +total(C, N);
          .print(C, ": ", N, " voto(s)");
      };
      .findall(par(N, C), total(C, N), Pares);
      .max(Pares, par(Max, Eleito));
      .print("eleito: ", Eleito, " com ", Max, " voto(s)");
      .stopMAS.
