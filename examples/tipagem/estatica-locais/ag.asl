atender(ana).
ocupado :- atender(ana).
!atender(ana).
+atender(ana) <- .print(1).
+!trabalhar : atender(ana) <- .print(2).
+!a <- -+atender(ana).
+!b <- !atender(ana).
+!c <- ?atender(ana).
+!d <- atender(ana).
+!e <- for (.member(X, [1])) { ?atender(ana) }.
