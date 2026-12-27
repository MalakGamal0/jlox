package com.craftinginterpreters.lox;

abstract class Expr {
    static class Literal extends Expr {
        Literal(Object value) {
            this.value = value;
        }
        final Object  value;
    }

    static class Grouping extends Expr {
        Grouping(Expr expr){
            this.expr = expr;
        }
        final Expr expr;
    }

    static class Unary extends Expr{
        Unary(Token operator, Expr right ){
            this.operator = operator;
            this.right = right;
        }
        final Token operator;
        final Expr right;
    }

    static class Binary extends Expr {
        Binary(Expr left, Token operator, Expr right){
            this.left = left;
            this.operator = operator;
            this.right = right;
        }
        final Expr left;
        final Token operator;
        final Expr right;
    }
}
