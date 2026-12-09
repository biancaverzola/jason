mochila(amarela). mochila(azul). mochila(branca). mochila(verde). mochila(vermelha).
nome(ana). nome(cintia). nome(isabela). nome(rafaela). nome(sabrina).
visitar(avos). visitar(irmaos). visitar(pais). visitar(sobrinhos). visitar(tios).
poltrona(4). poltrona(11). poltrona(28). poltrona(34). poltrona(42).
musica(mpb). musica(pop). musica(rock). musica(samba). musica(sertanejo).
suco(abacaxi). suco(laranja). suco(limao). suco(maca). suco(uva).

aoLado(X, Y, L) :- .nth(I, L, X) & .nth(J, L, Y) & (I == J + 1 | J == I + 1).
aEsquerda(X, Y, L) :- .nth(I, L, X) & .nth(J, L, Y) & I < J.
exatamenteAEsquerda(X, Y, L) :- .nth(I, L, X) & .nth(J, L, Y) & I == J - 1.
exatamenteADireita(X, Y, L) :- exatamenteAEsquerda(Y, X, L).
entre(X, Y, Z, L) :- .nth(I, L, X) & .nth(J, L, Y) & .nth(K, L, Z) & I > J & I < K.
noCanto(X, L) :- .nth(0, L, X) | .nth(4, L, X).

todosDiferentes([]).
todosDiferentes([H | T]) :- not .member(H, T) & todosDiferentes(T).

solucao(L) :-
    L = [ passageira(M1, N1, V1, P1, Mu1, S1),
          passageira(M2, N2, V2, P2, Mu2, S2),
          passageira(M3, N3, V3, P3, Mu3, S3),
          passageira(M4, N4, V4, P4, Mu4, S4),
          passageira(M5, N5, V5, P5, Mu5, S5) ] &

    // dicas
    exatamenteADireita(passageira(_, cintia, _, _, _, _), passageira(_, _, _, _, _, limao), L) &
    entre(passageira(verde, _, _, _, _, _), passageira(_, _, pais, _, _, _), passageira(_, _, _, 42, _, _), L) &
    aoLado(passageira(_, _, _, _, sertanejo, _), passageira(_, _, _, _, _, limao), L) &
    aEsquerda(passageira(azul, _, _, _, _, _), passageira(_, _, irmaos, _, _, _), L) &
    noCanto(passageira(_, isabela, _, _, _, _), L) &
    exatamenteADireita(passageira(verde, _, _, _, _, _), passageira(amarela, _, _, _, _, _), L) &
    aoLado(passageira(_, rafaela, _, _, _, _), passageira(_, _, _, 11, _, _), L) &
    entre(passageira(_, _, _, _, samba, _), passageira(_, _, _, _, _, maca), passageira(_, _, _, _, rock, _), L) &
    Mu2 = mpb &
    aoLado(passageira(_, _, _, 4, _, _), passageira(_, _, _, _, rock, _), L) &
    exatamenteADireita(passageira(_, sabrina, _, _, _, _), passageira(_, _, tios, _, _, _), L) &
    exatamenteAEsquerda(passageira(_, _, _, 28, _, _), passageira(_, _, _, 34, _, _), L) &
    entre(passageira(_, _, _, _, _, maca), passageira(_, _, _, _, mpb, _), passageira(_, _, sobrinhos, _, _, _), L) &
    aEsquerda(passageira(verde, _, _, _, _, _), passageira(_, _, _, _, _, uva), L) &
    noCanto(passageira(_, _, _, _, _, abacaxi), L) &
    exatamenteADireita(passageira(_, _, tios, _, _, _), passageira(_, _, _, _, pop, _), L) &
    entre(passageira(branca, _, _, _, _, _), passageira(_, ana, _, _, _, _), passageira(azul, _, _, _, _, _), L) &
    aoLado(passageira(_, _, _, 34, _, _), passageira(_, _, _, _, sertanejo, _), L) &
    aEsquerda(passageira(branca, _, _, _, _, _), passageira(_, _, _, 11, _, _), L) &

    // completa o que as dicas não fixaram
    mochila(M1) & mochila(M2) & mochila(M3) & mochila(M4) & mochila(M5) &
    todosDiferentes([M1, M2, M3, M4, M5]) &
    nome(N1) & nome(N2) & nome(N3) & nome(N4) & nome(N5) &
    todosDiferentes([N1, N2, N3, N4, N5]) &
    visitar(V1) & visitar(V2) & visitar(V3) & visitar(V4) & visitar(V5) &
    todosDiferentes([V1, V2, V3, V4, V5]) &
    poltrona(P1) & poltrona(P2) & poltrona(P3) & poltrona(P4) & poltrona(P5) &
    todosDiferentes([P1, P2, P3, P4, P5]) &
    musica(Mu1) & musica(Mu2) & musica(Mu3) & musica(Mu4) & musica(Mu5) &
    todosDiferentes([Mu1, Mu2, Mu3, Mu4, Mu5]) &
    suco(S1) & suco(S2) & suco(S3) & suco(S4) & suco(S5) &
    todosDiferentes([S1, S2, S3, S4, S5]).

!resolver.

+!resolver : solucao(L)
   <- for (.member(P, L)) { .print(P) };
      .stopMAS.

+!resolver <- .print("nenhuma solucao encontrada"); .stopMAS.
