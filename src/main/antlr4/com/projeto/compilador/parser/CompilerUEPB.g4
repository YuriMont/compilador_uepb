grammar CompilerUEPB;

// ======================================
// REGRAS PRINCIPAIS
// ======================================

program
    : statement* EOF
    ;

statement
    : variableDeclaration
    | inputStatement      // antes de assignment: "x = input();" casa com as duas e o ANTLR escolhe a primeira
    | assignment
    | printStatement
    | ifStatement
    | whileStatement
    | block
    | typeofStatement
    ;

block
    : LBRACE statement* RBRACE
    ;

// ======================================
// VARIÁVEIS E TIPOS
// ======================================

variableDeclaration
    : LET ID COLON type
      (ASSIGN expression)?
      SEMICOLON
    ;

assignment
    : ID ASSIGN expression SEMICOLON
    ;

type
    : INT_TYPE
    | FLOAT_TYPE
    | STRING_TYPE
    | BOOLEAN_TYPE
    ;

// ======================================
// CONDICIONAIS
// ======================================

ifStatement
    : IF LPAREN expression RPAREN block
      (ELSE (ifStatement | block))?
    ;

// ======================================
// LOOPS
// ======================================

whileStatement
    : WHILE LPAREN expression RPAREN block
    ;

// ======================================
// SAÍDA
// ======================================

printStatement
    : PRINT LPAREN expression RPAREN SEMICOLON
    ;

// ======================================
// COMANDOS DE DOMÍNIO (instruções nativas exclusivas)
// ======================================

// Leitura de entrada do usuário: <var> = input();
// Declara <var> como string se ainda não existir. Também vale: let <var>: string = input();
inputStatement
    : ID ASSIGN INPUT LPAREN RPAREN SEMICOLON
    ;

// Verificação de tipo: typeof(<expressao>);
typeofStatement
    : TYPEOF LPAREN expression RPAREN SEMICOLON
    ;

// ======================================
// EXPRESSÕES
// ======================================

expression
    : logicalOr
    ;

logicalOr
    : logicalAnd (OR logicalAnd)*
    ;

logicalAnd
    : equality (AND equality)*
    ;

equality
    : comparison ((EQUAL | NOT_EQUAL) comparison)*
    ;

comparison
    : additive
      ((GREATER | LESS | GREATER_EQUAL | LESS_EQUAL) additive)*
    ;

additive
    : multiplicative ((PLUS | MINUS) multiplicative)*
    ;

multiplicative
    : unary ((MULTIPLY | DIVIDE | MODULO) unary)*
    ;

unary
    : (NOT | MINUS) unary
    | primary
    ;

primary
    : INT
    | FLOAT
    | STRING
    | TRUE
    | FALSE
    | ID
    | INPUT LPAREN RPAREN
    | TYPEOF LPAREN expression RPAREN
    | LPAREN expression RPAREN
    ;

// ======================================
// PALAVRAS RESERVADAS
// ======================================

LET           : 'let';
IF            : 'if';
ELSE          : 'else';
WHILE         : 'while';
PRINT         : 'print';
INPUT         : 'input';
TYPEOF        : 'typeof';

INT_TYPE      : 'int';
FLOAT_TYPE    : 'float';
STRING_TYPE   : 'string';
BOOLEAN_TYPE  : 'boolean';

TRUE          : 'true';
FALSE         : 'false';

// ======================================
// OPERADORES
// ======================================

ASSIGN        : '=';
EQUAL         : '==';
NOT_EQUAL     : '!=';

GREATER_EQUAL : '>=';
LESS_EQUAL    : '<=';
GREATER       : '>';
LESS          : '<';

PLUS          : '+';
MINUS         : '-';
MULTIPLY      : '*';
DIVIDE        : '/';
MODULO        : '%';

AND           : '&&';
OR            : '||';
NOT           : '!';

// ======================================
// SÍMBOLOS
// ======================================

LPAREN        : '(';
RPAREN        : ')';

LBRACE        : '{';
RBRACE        : '}';

COLON         : ':';
SEMICOLON     : ';';

// ======================================
// LITERAIS
// ======================================

FLOAT
    : [0-9]+ '.' [0-9]+
    ;

INT
    : [0-9]+
    ;

STRING
    : '"' (~["\\\r\n] | '\\' ["\\nrt])* '"'
    ;

ID
    : [a-zA-Z_][a-zA-Z_0-9]*
    ;

// ======================================
// ESPAÇOS E COMENTÁRIOS
// ======================================

COMMENT
    : '//' ~[\r\n]* -> skip
    ;

WS
    : [ \t\r\n]+ -> skip
    ;
