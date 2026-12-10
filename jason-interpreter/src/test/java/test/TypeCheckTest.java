package test;

import java.io.StringReader;

import jason.asSemantics.Agent;
import jason.asSyntax.ASSyntax;
import jason.mas2j.MAS2JProject;
import jason.mas2j.parser.mas2j;
import jason.typecheck.StaticTypeCheck;
import jason.typecheck.TypeCheckReport;
import junit.framework.TestCase;

/** Testes do verificador estático de tipos (pacote jason.typecheck). */
public class TypeCheckTest extends TestCase {

    /** verifica o código e retorna o relatório */
    private TypeCheckReport check(String code) {
        return StaticTypeCheck.checkCode(code, null);
    }

    /** verifica o código usando as declarações do .mas2j informado */
    private TypeCheckReport check(String mas2j, String code) throws Exception {
        MAS2JProject project = new mas2j(new StringReader(mas2j)).mas();
        return StaticTypeCheck.checkCode(code, project);
    }

    /** confere a quantidade de problemas (e mostra o relatório se não bater) */
    private void assertProblems(int expected, TypeCheckReport r) {
        assertEquals(r.format(), expected, r.getProblems().size());
    }

    /** confere que algum problema contém o texto */
    private void assertHasProblem(String text, TypeCheckReport r) {
        for (TypeCheckReport.Problem p : r.getProblems())
            if (p.toString().contains(text))
                return;
        fail("esperava um problema contendo '" + text + "', mas o relatório foi:\n" + r.format());
    }

    // ---- crenças e objetivos iniciais ------------------------------------

    public void testCodeWithoutDeclarations() {
        assertTrue(check("temperatura(forno, \"duzentos\"). !g. +!g <- x(1).").isOk());
    }

    public void testCorrectBelief() {
        assertTrue(check("{ type(temperatura(atom, number)) } temperatura(forno, 200).").isOk());
    }

    public void testWrongTypeInBelief() {
        TypeCheckReport r = check("{ type(temperatura(atom, number)) } temperatura(forno, \"duzentos\").");
        assertProblems(1, r);
        assertHasProblem("argumento 2: esperado number, encontrado string", r);
    }

    public void testWrongTypeInInitialGoal() {
        assertProblems(1, check("{ type(cozinhar(atom)) } !cozinhar(10)."));
    }

    public void testUndeclaredArityIsNotChecked() {
        // decisão 6a (opção B): pos/3 não foi declarado, então não é verificado
        assertTrue(check("{ type(pos(number, number)) } pos(1, 2). pos(robo, 1, 2).").isOk());
    }

    public void testAnnotationsAreIgnored() {
        assertTrue(check("{ type(idade(number)) } idade(30)[source(bob), fonte(\"x\")].").isOk());
    }

    // ---- tipos -------------------------------------------------------------

    public void testTrueAndFalseAreAtoms() {
        // não existe tipo boolean: true e false são átomos
        assertTrue(check("{ type(estado(atom)) } estado(true). estado(false).").isOk());
        assertProblems(1, check("{ type(estado(number)) } estado(true)."));
        assertHasProblem("tipo desconhecido 'boolean'", check("{ type(ligado(boolean)) } ligado(true)."));
    }

    public void testAny() {
        assertTrue(check("{ type(valor(any)) } valor(1). valor(a). valor(\"s\"). valor([1]). valor(f(x)).").isOk());
    }

    public void testStructType() {
        String decls = "{ type(pos(number, number), localizacao(atom, pos)) } ";
        assertTrue(check(decls + "localizacao(robo, pos(3, 5)).").isOk());
        assertHasProblem("esperado pos, encontrado number", check(decls + "localizacao(robo, 7)."));
        assertHasProblem("encontrado a estrutura ponto(1,2)", check(decls + "localizacao(robo, ponto(1, 2))."));
        // os argumentos da estrutura também são verificados
        assertHasProblem("esperado number, encontrado string", check(decls + "localizacao(robo, pos(3, \"cinco\"))."));
    }

    public void testList() {
        assertTrue(check("{ type(itens(list)) } itens([1, a, \"b\"]).").isOk());
        assertProblems(1, check("{ type(itens(list)) } itens(a)."));
    }

    public void testListOf() {
        String decls = "{ type(pos(number, number), caminho(list(pos))) } ";
        assertTrue(check(decls + "caminho([pos(1,2), pos(3,4)]). caminho([]).").isOk());
        assertHasProblem("elemento 2: esperado pos, encontrado atom", check(decls + "caminho([pos(1,2), forno])."));
    }

    // ---- tipos enumerados: cor = [amarela, azul, ...] -----------------------

    private static final String COR = "{ type(cor = [amarela, azul, vermelha], mochila(cor), levar(cor)) } ";

    public void testEnumValues() {
        assertTrue(check(COR + "mochila(amarela). mochila(vermelha). !levar(azul).").isOk());
        TypeCheckReport r = check(COR + "mochila(vermelho).");
        assertProblems(1, r);
        assertHasProblem("argumento 1: esperado cor (amarela, azul, vermelha), encontrado vermelho", r);
        assertProblems(1, check(COR + "!levar(verde)."));
        assertProblems(1, check(COR + "+!x <- +mochila(vermelho)."));
        assertProblems(1, check(COR + "+!x : mochila(vermelho) <- true."));
        // outros tipos de valor também não servem
        assertHasProblem("esperado cor, encontrado number", check(COR + "mochila(3)."));
        assertHasProblem("esperado cor, encontrado string", check(COR + "mochila(\"azul\")."));
    }

    public void testEnumVariables() {
        // C vem de mochila(C): é cor
        assertTrue(check(COR + "+!x : mochila(C) <- !levar(C).").isOk());
        assertTrue(check(COR + "+!x : mochila(C) & C == azul <- true.").isOk());
        assertHasProblem("encontrado vermelho", check(COR + "+!x : mochila(C) & C == vermelho <- true."));
        // o átomo passa por uma variável antes
        assertTrue(check(COR + "+!x <- C = azul; +mochila(C).").isOk());
        assertHasProblem("encontrado vermelho", check(COR + "+!x <- C = vermelho; +mochila(C)."));
        // cor é um átomo: pode ser usada onde se espera atom
        assertTrue(check(COR + "{ type(nome(atom)) } +!x : mochila(C) <- +nome(C).").isOk());
        // mas não onde se espera number
        assertProblems(1, check(COR + "{ type(idade(number)) } +!x : mochila(C) <- +idade(C)."));
    }

    public void testEnumInList() {
        String decls = "{ type(cor = [amarela, azul], cores(list(cor))) } ";
        assertTrue(check(decls + "cores([amarela, azul]).").isOk());
        assertHasProblem("elemento 2: esperado cor (amarela, azul), encontrado roxo", check(decls + "cores([azul, roxo])."));
    }

    public void testEnumInMas2j() throws Exception {
        String mas = "MAS m { agents: a; types { cor = [amarela, azul]; mochila(cor); } }";
        assertTrue(check(mas, "mochila(azul).").isOk());
        assertHasProblem("tipo declarado em: mas2j:1", check(mas, "mochila(roxo)."));
        // sobrescrita no .asl
        assertTrue(check(mas, "{ type(cor = [roxo]) } mochila(roxo).").isOk());
    }

    public void testNumberEnum() {
        String decls = "{ type(nota = [1, 2, 3, 4, 5], avaliacao(atom, nota)) } ";
        assertTrue(check(decls + "avaliacao(filme, 4). avaliacao(livro, 1).").isOk());
        assertHasProblem("argumento 2: esperado nota (1, 2, 3, 4, 5), encontrado 7", check(decls + "avaliacao(filme, 7)."));
        assertHasProblem("esperado nota, encontrado string", check(decls + "avaliacao(filme, \"4\")."));
        assertHasProblem("esperado nota, encontrado atom", check(decls + "avaliacao(filme, quatro)."));
        // nota é um número: pode ir em contas e comparações
        assertTrue(check(decls + "+!x : avaliacao(F, N) & N > 3 <- X = N + 1.").isOk());
        assertTrue(check(decls + "{ type(peso(number)) } +!x : avaliacao(F, N) <- +peso(N).").isOk());
        // valor que passa por variável ou comparação
        assertHasProblem("encontrado 7", check(decls + "+!x <- N = 7; +avaliacao(filme, N)."));
        assertHasProblem("encontrado 9", check(decls + "+!x : avaliacao(F, N) & N == 9 <- true."));
        // limitação: o resultado de uma conta não é conferido
        assertTrue(check(decls + "+!x : avaliacao(F, N) <- +avaliacao(F, N + 5).").isOk());
        // números negativos e decimais
        assertTrue(check("{ type(d = [-1, 0, 2.5], v(d)) } v(-1). v(2.5).").isOk());
        assertProblems(1, check("{ type(d = [-1, 0, 2.5], v(d)) } v(1)."));
    }

    public void testStringEnum() {
        String decls = "{ type(tamanho = [\"P\", \"M\", \"G\"], camisa(tamanho)) } ";
        assertTrue(check(decls + "camisa(\"M\").").isOk());
        assertHasProblem("esperado tamanho (\"P\", \"M\", \"G\"), encontrado \"GG\"", check(decls + "camisa(\"GG\")."));
        assertHasProblem("esperado tamanho, encontrado atom", check(decls + "camisa(m)."));
        assertTrue(check(decls + "{ type(nome(string)) } +!x : camisa(T) <- +nome(T).").isOk());
    }

    public void testEnumInMas2jWithNumbersAndStrings() throws Exception {
        String mas = "MAS m { agents: a; types { nota = [1, 2, -3, 4.5]; t = [\"P\", \"M\"]; b = [true, false, talvez]; v(nota, t, b); } }";
        assertTrue(check(mas, "v(-3, \"P\", talvez). v(4.5, \"M\", true).").isOk());
        assertProblems(3, check(mas, "v(3, \"G\", nao)."));
    }

    public void testStructEnum() {
        String decls = "{ type(canto = [pos(0,0), pos(0,9), pos(9,0), pos(9,9)], alvo(canto)) } ";
        assertTrue(check(decls + "alvo(pos(0,0)). alvo(pos(9,9)).").isOk());
        assertHasProblem("esperado canto (pos(0,0), pos(0,9), pos(9,0), pos(9,9)), encontrado pos(5,5)", check(decls + "alvo(pos(5,5))."));
        assertHasProblem("esperado canto, encontrado a estrutura ponto(1)", check(decls + "alvo(ponto(1))."));
        assertHasProblem("esperado canto, encontrado atom", check(decls + "alvo(forno)."));
        // com variáveis dentro: não dá para saber
        assertTrue(check(decls + "+!x : posicao(X, Y) <- +alvo(pos(X, Y)).").isOk());
        // valor que passa por variável
        assertHasProblem("encontrado pos(5,5)", check(decls + "+!x <- P = pos(5,5); +alvo(P)."));
        assertTrue(check(decls + "+!x <- P = pos(0,9); +alvo(P).").isOk());
        // um canto também é um pos
        assertTrue(check(decls + "{ type(pos(number, number), atual(pos)) } +!x : alvo(P) <- +atual(P).").isOk());
        // os valores são conferidos contra a declaração de pos
        assertHasProblem("argumento 2: esperado number, encontrado string", check("{ type(pos(number, number), canto = [pos(0, \"a\")]) }"));
    }

    public void testStructEnumInMas2j() throws Exception {
        String mas = "MAS m { agents: a; types { canto = [pos(0,0), pos(-1,9)]; alvo(canto); } }";
        assertTrue(check(mas, "alvo(pos(-1,9)).").isOk());
        assertProblems(1, check(mas, "alvo(pos(1,9))."));
    }

    public void testInvalidEnumDeclarations() {
        assertHasProblem("tipo enumerado inválido", check("{ type(cor = [amarela, 3]) }"));       // misturado
        assertHasProblem("tipo enumerado inválido", check("{ type(cor = [1, \"a\"]) }"));         // misturado
        assertHasProblem("tipo enumerado inválido", check("{ type(cor = [f(1), g(2)]) }"));       // estruturas diferentes
        assertHasProblem("tipo enumerado inválido", check("{ type(cor = [f(1), a]) }"));          // misturado
        assertHasProblem("tipo enumerado inválido", check("{ type(cor = [f(X)]) }"));             // estrutura com variável
        assertHasProblem("tipo enumerado inválido", check("{ type(cor = [X]) }"));                // variável
        assertHasProblem("tipo enumerado inválido", check("{ type(cor = []) }"));
        assertHasProblem("tipo enumerado inválido", check("{ type(number = [a]) }"));
        assertHasProblem("declaração duplicada", check("{ type(cor = [a]) } { type(cor = [b]) }"));
        assertHasProblem("tipo enumerado e como predicado", check("{ type(cor = [a], cor(atom)) }"));
    }

    public void testComparisonsOption() throws Exception {
        String decls = "{ type(temperatura(atom, number), nome(string), cor = [amarela, azul], mochila(cor)) } ";
        String code = decls
            + "+!a <- \"alta\" > 180 & 5 == \"a\". "
            + "+!b : temperatura(F, T) & T > \"abc\" <- true. "
            + "+!c : mochila(C) & C == azull <- true. ";
        assertProblems(4, check(code));                    // ligado (padrão)
        java.util.logging.LogManager lm = java.util.logging.LogManager.getLogManager();
        try {
            lm.readConfiguration(new java.io.ByteArrayInputStream("jason.typecheck.comparisons = false".getBytes()));
            assertTrue(check(code).isOk());                // desligado: nenhuma comparação é conferida
            // contas e = continuam sendo conferidos
            assertProblems(1, check(decls + "+!d <- N = \"um\"; X = N * 2."));
            assertProblems(1, check(decls + "+!e <- X = 5; X = \"a\"."));
            assertProblems(1, check(decls + "+!f <- C = vermelho; +mochila(C)."));
        } finally {
            lm.readConfiguration();
        }
    }

    public void testForcedWithoutDeclarations() throws Exception {
        // projeto SEM nenhum tipo declarado
        java.io.File dir = java.nio.file.Files.createTempDirectory("tipos").toFile();
        java.nio.file.Files.writeString(new java.io.File(dir, "ag.asl").toPath(), "+!g : \"alta\" > 180 <- true.");
        java.io.File mas = new java.io.File(dir, "t.mas2j");
        java.nio.file.Files.writeString(mas.toPath(), "MAS t { agents: ag; }");
        MAS2JProject project = MAS2JProject.parse(mas.getAbsolutePath());
        project.getSourcePaths().addPath(dir.getAbsolutePath());   // onde estão os .asl (como faz o RunLocalMAS)
        project.fixAgentsSrc();
        java.util.logging.LogManager lm = java.util.logging.LogManager.getLogManager();
        try {
            assertNull(StaticTypeCheck.check(project, new TypeCheckReport()));      // sem a opção: não verifica
            lm.readConfiguration(new java.io.ByteArrayInputStream("jason.typecheck = true".getBytes()));
            TypeCheckReport r = StaticTypeCheck.check(project, new TypeCheckReport());
            assertNotNull(r);                                                        // com a opção: verifica
            assertHasProblem("comparação \"alta\" > 180: esperado number, encontrado string", r);
        } finally {
            lm.readConfiguration();
        }
    }

    public void testListThroughVariable() {
        // a lista passa por uma variável antes de ser usada: os elementos continuam sendo conferidos
        String decls = "{ type(notas(list(number))) } ";
        TypeCheckReport r = check(decls + "+!d <- L = [1, \"a\"]; +notas(L).");
        assertProblems(1, r);
        assertHasProblem("elemento 2: esperado number, encontrado string", r);
        // ordem inversa: L já é list(number) quando recebe a lista
        r = check(decls + "+!e <- ?notas(L); L = [1, \"a\"].");
        assertProblems(1, r);
        assertHasProblem("elemento 2: esperado number, encontrado string", r);
        // casos certos
        assertTrue(check(decls + "+!f <- L = [1, 2]; +notas(L).").isOk());
        assertTrue(check(decls + "+!g <- L = [1, \"a\"].").isOk());      // L sem declaração: livre
        assertTrue(check(decls + "+!h <- L = [1, X]; +notas(L); Y = X + 1.").isOk());
        // a variável de dentro da lista ganha o tipo do elemento
        assertProblems(1, check("{ type(notas(list(number)), nome(string)) } +!i <- L = [X]; +notas(L); +nome(X)."));
    }

    // ---- declarações inválidas ------------------------------------------

    public void testUnknownTypeName() {
        assertHasProblem("tipo desconhecido 'cores'", check("{ type(cor(cores)) } cor(azul)."));
    }

    public void testArithFunction() {
        // bug encontrado em 07/11: X = math.abs(-3) quebrava o verificador
        assertTrue(check("+!g <- X = math.abs(-3); Y = X + 1.").isOk());
        assertProblems(1, check("{ type(nome(string)) } +!g <- X = math.abs(-3); +nome(X)."));
    }

    public void testNestedArithmetic() {
        // bug encontrado em 07/11: contas dentro de predicados e contas dentro de contas não eram conferidas
        String decls = "{ type(nome(string), temperatura(atom, number)) } ";
        assertHasProblem("operação N*2: esperado number, encontrado string", check(decls + "+!a : nome(N) <- +temperatura(forno, N * 2)."));
        assertHasProblem("esperado number, encontrado string", check(decls + "+!b : nome(N) <- X = (N * 2) + 1."));
        assertTrue(check(decls + "+!c : temperatura(F, T) <- +temperatura(F, (T * 2) + 1).").isOk());
    }

    public void testInternalActionDeclaration() {
        assertHasProblem("não dá para declarar o tipo de uma ação interna (.print)", check("{ type(.print(string)) }"));
        // sem o ponto, print é um nome comum (crença, objetivo ou ação do ambiente): é verificado
        assertProblems(1, check("{ type(print(string)) } +!g <- print(7)."));
    }

    public void testDuplicateDeclaration() {
        assertHasProblem("declaração duplicada", check("{ type(idade(number)) } { type(idade(string)) }"));
        // repetir a mesma declaração não é problema
        assertTrue(check("{ type(idade(number)) } { type(idade(number)) }").isOk());
    }

    public void testSeveralDeclarationsInOneDirective() {
        TypeCheckReport r = check("{ type(a(number), b(string)) } a(\"x\"). b(1).");
        assertProblems(2, r);
    }

    // ---- planos e variáveis (inferência nível 2) ------------------------

    public void testVariableFromContextUsedInBody() {
        // o exemplo da proposta (seção 4.4)
        String code = "{ type(temperatura(atom, number), ligar(atom)) } "
                    + "+!verificar : temperatura(forno, T) <- ligar(T).";
        TypeCheckReport r = check(code);
        assertProblems(1, r);
        assertHasProblem("esperado atom, encontrado number (T vem de temperatura/2", r);
    }

    public void testVariableFromTrigger() {
        assertProblems(1, check("{ type(cozinhar(atom), contar(number)) } +!cozinhar(X) <- contar(X)."));
    }

    public void testEachPlanHasItsOwnVariables() {
        String code = "{ type(a(number), b(string)) } "
                    + "+!p1 : a(X) <- .print(X). "
                    + "+!p2 : b(X) <- .print(X).";
        assertTrue(check(code).isOk());
    }

    public void testWrongConstantInBody() {
        TypeCheckReport r = check("{ type(temperatura(atom, number)) } +!g <- +temperatura(forno, \"baixa\"); -temperatura(forno, x).");
        assertProblems(2, r);
    }

    public void testArithmeticInfersNumber() {
        String code = "{ type(nome(string)) } +!g : nome(N) <- X = N * 2.";
        assertHasProblem("operação N*2: esperado number, encontrado string", check(code));
    }

    public void testArithmeticResultIsNumber() {
        String code = "{ type(temperatura(atom, number), servir(atom)) } "
                    + "+!g : temperatura(forno, T) <- N = T + 10; servir(N).";
        assertHasProblem("esperado atom, encontrado number (N vem de", check(code));
    }

    public void testComparisonWithNumberInfersNumber() {
        String code = "{ type(nome(string)) } +!g : nome(N) & N > 10 <- .print(N).";
        assertProblems(1, check(code));
    }

    public void testComparisonWithoutNumbersInfersNothing() {
        // em Jason, > também compara átomos e strings: não é erro
        String code = "{ type(nome(string)) } +!g : nome(N) & N > \"abc\" <- .print(N).";
        assertTrue(check(code).isOk());
    }

    public void testOrderComparisonBetweenIncompatibleTypes() {
        // nenhum lado é número, mas os tipos são diferentes
        assertHasProblem("os dois lados têm tipos incompatíveis",
                check("{ type(nome(string)) } +!g : nome(N) & N > abc <- .print(N)."));
        // mesmo tipo: continua permitido
        assertTrue(check("{ type(cor(atom)) } +!g : cor(C) & C > azul <- .print(C).").isOk());
        // tipo desconhecido: continua aceito
        assertTrue(check("{ type(nome(string)) } +!g : x(V) & V > abc <- .print(V).").isOk());
    }

    public void testUnification() {
        String code = "{ type(idade(number)) } +!g <- Z = \"texto\"; +idade(Z).";
        assertHasProblem("Z vem de unificação", check(code));
    }

    public void testIfWhileFor() {
        String decls = "{ type(idade(number), nome(string)) } ";
        assertProblems(1, check(decls + "+!g <- if (idade(A)) { +nome(A) }."));
        assertProblems(1, check(decls + "+!g <- if (true) { .print(x) } else { +idade(\"x\") }."));
        assertProblems(1, check(decls + "+!g <- while (idade(A)) { +nome(A) }."));
        assertProblems(1, check(decls + "+!g <- for (idade(A)) { +nome(A) }."));
    }

    public void testNotAndUnaryMinus() {
        // "not" e o menos unário só têm um lado (não podem quebrar o verificador)
        assertTrue(check("{ type(idade(number)) } +!g : not idade(_) & X = -3 <- Y = -X; +idade(Y).").isOk());
        assertProblems(1, check("{ type(idade(number), nome(string)) } +!g : not idade(A) <- +nome(A)."));
    }

    public void testRule() {
        String code = "{ type(idade(number), nome(string)) } velho(P) :- idade(I) & I > 60 & nome(I).";
        assertProblems(1, check(code));
    }

    public void testInternalActionArgumentsAreNotChecked() {
        // nível 3 (ações internas) e o conteúdo do .send ficaram para depois
        assertTrue(check("{ type(idade(number)) } +!g <- .send(bob, tell, idade(\"x\")); .print(idade(\"y\")).").isOk());
    }

    public void testAddPlanWrittenInCode() {
        // plano escrito no próprio código como argumento de .add_plan: verificado na etapa estática
        String d = "{ type(temperatura(atom, number)) } ";
        assertTrue(check(d + "+!a <- .add_plan({ +!g <- +temperatura(forno, 200) }).").isOk());
        TypeCheckReport r = check(d + "+!a <- .add_plan({ +!g <- +temperatura(forno, \"alta\") }).");
        assertProblems(1, r);
        assertHasProblem("\"alta\"", r);
        // lista de planos
        assertProblems(1, check(d + "+!a <- .add_plan([{ +!g <- +temperatura(forno, 1) }, { +!h <- ?temperatura(forno, x) }])."));
    }

    // ---- .mas2j e sobrescrita ---------------------------------------------

    public void testMas2jDeclarations() throws Exception {
        String mas = "MAS m { agents: a; types { temperatura(atom, number); } }";
        assertTrue(check(mas, "temperatura(forno, 200).").isOk());
        TypeCheckReport r = check(mas, "temperatura(forno, \"x\").");
        assertProblems(1, r);
        assertHasProblem("tipo declarado em: mas2j:1", r);
    }

    public void testAgentParametersInMas2j() throws Exception {
        // crenças e objetivos iniciais passados como parâmetro do agente no .mas2j
        String ok  = "MAS m { agents: a [beliefs=\"temperatura(forno, 200)\", goals=\"servir(bolo)\"]; types { temperatura(atom, number); servir(atom); } }";
        assertTrue(check(ok, "").isOk());
        String bad = "MAS m { agents: a [beliefs=\"temperatura(forno, quente)\", goals=\"servir(10)\"]; types { temperatura(atom, number); servir(atom); } }";
        TypeCheckReport r = check(bad, "");
        assertProblems(2, r);
        assertHasProblem("parâmetro beliefs do agente a", r);
        assertHasProblem("parâmetro goals do agente a", r);
    }

    public void testAgentOverridesMas2j() throws Exception {
        String mas = "MAS m { agents: a; types { temperatura(atom, number); servir(atom); } }";
        String code = "{ type(temperatura(atom, string)) } temperatura(forno, \"alta\"). servir(10).";
        TypeCheckReport r = check(mas, code);
        assertProblems(1, r); // temperatura foi sobrescrito; servir continua valendo
        assertHasProblem("servir(10)", r);

        r = check(mas, "{ type(temperatura(atom, string)) } temperatura(forno, 10).");
        assertHasProblem("sobrescreve a declaração do .mas2j", r);
    }

    public void testMas2jToStringKeepsTypes() throws Exception {
        String mas = "MAS m { agents: a; types { pos(number, number); caminho(list(pos)); } }";
        MAS2JProject p1 = new mas2j(new StringReader(mas)).mas();
        MAS2JProject p2 = new mas2j(new StringReader(p1.toString())).mas();
        assertEquals(p1.getTypeDecls(), p2.getTypeDecls());
    }

    public void testMas2jListType() throws Exception {
        String mas = "MAS m { agents: a; types { pos(number, number); caminho(list(pos)); } }";
        assertTrue(check(mas, "caminho([pos(1,2)]).").isOk());
        assertProblems(1, check(mas, "caminho([1])."));
    }

    // ---- execução normal --------------------------------------------------

    public void testDirectiveIsIgnoredWhenNotChecking() throws Exception {
        // decisão 3c: com a verificação desligada, a diretiva é aceita e ignorada
        Agent ag = new Agent();
        ag.setConsiderToAddMIForThisAgent(false);
        ag.initAg();
        ag.parseAS(new StringReader("{ type(temperatura(atom, number)) } temperatura(forno, \"duzentos\")."), "t.asl");
        assertEquals(1, ag.getInitialBels().size());
        assertEquals(ASSyntax.parseLiteral("temperatura(forno, \"duzentos\")"), ag.getInitialBels().get(0));
    }

    /** palavras reservadas do .mas2j (ex.: at) podem ser nomes de predicado, de tipo e de valor no bloco types */
    public void testReservedWordsInTypesBlock() throws Exception {
        String mas = "MAS m { agents: robo; types { lugar = [fridge, owner, at]; at(atom, lugar); verbose(at); } }";
        assertTrue(check(mas, "at(robot, fridge). verbose(at(robot, at)).").isOk());
        TypeCheckReport r = check(mas, "at(robot, cozinha).");
        assertProblems(1, r);
        assertHasProblem("cozinha", r);
    }
}
