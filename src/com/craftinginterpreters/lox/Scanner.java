package com.craftinginterpreters.lox;

import static com.craftinginterpreters.lox.TokenType.*;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Scanner {
  private final String src;
  private final List<Token> tokens = new ArrayList<>();
 private static final Map<String, TokenType> isKeyword  = new HashMap<>();  
  private int line = 1;
  private int start = 0;
  private int curr = 0;
  Scanner(String src) { this.src = src; }

  static {
    /*AND, CLASS, ELSE, FALSE, FUN, FOR, IF, NIL, OR,
  PRINT, RETURN, SUPER, THIS, TRUE, VAR, WHILE,
     */
    isKeyword.put("and", AND);
    isKeyword.put("class", CLASS);
    isKeyword.put("else", ELSE);
    isKeyword.put("false", FALSE);
    isKeyword.put("fun", FUN);
    isKeyword.put("for", FOR);
    isKeyword.put("if", IF);
    isKeyword.put("nil", NIL);
    isKeyword.put("or", OR);
    isKeyword.put("print", PRINT);
    isKeyword.put("return", RETURN);
    isKeyword.put("super", SUPER);
    isKeyword.put("this", THIS);
    isKeyword.put("true", TRUE);
    isKeyword.put("var", VAR);
    isKeyword.put("while", WHILE);
  }
  public List<Token> scanTokens() {
    while (!isEnd()) {
      start = curr;
      scanToken();
    }
    /*at the end */
    tokens.add(new Token(EOF, "", null, line));
    return tokens;
  }
  /*Strings, Numbers */
  private void addToken(TokenType type, Object literal) {
    /*build lexeme */
    String text = src.substring(start, curr);
    tokens.add(new Token(type, text, literal, line));
  }

  private void addToken(TokenType type) { addToken(type, null); }
  /*compare by ascii value */
  private boolean isDigit(char c) { return (c >= '0' && c <= '9'); }
  private char advance() { return src.charAt(curr++); }
  private boolean isEnd() { return curr == src.length(); }
  private boolean isNext(char ch) {
    if (isEnd() || src.charAt(curr) != ch)
      return false;
    curr++;
    return true;
  }
  private char peek() {
    if (isEnd())
      return '\0';
    return src.charAt(curr);
  }
  private char peekNext() {
    if (curr + 1 < src.length())
      return src.charAt(curr + 1);
    return '\0';
  }
  private void consumeString() {
    while (!isEnd() && peek() != '"') {
      if (peek() == '\n')
        line++;
      advance();
    }
    if (isEnd()) {
      Lox.error(line, "Unterminated string");
      return;
    }
    advance();
    String value = src.substring(start + 1, curr - 1);
    addToken(STRING, value);
  }

  private void consumeNumber() {
    while (!isEnd() && isDigit(peek())) {
      advance();
    }
    if (peek() == '.' && isDigit(peekNext())) {
      advance();
      while (!isEnd() && isDigit(peek())) {
        advance();
      }
    }
    String str = src.substring(start, curr);
    double number = Double.parseDouble(str);
    addToken(NUMBER, number);
  }
  /*number or char*/
  private boolean isAlpha(char c) {
    return (c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z');
  }
  private boolean isUnderScore(char c) { return c == '_'; }

  private void consumeIdentifier() {
    while (!isEnd() &&
           (isAlpha(peek()) || isUnderScore(peek()) || isDigit(peek()))) {
      advance();
    }
    String value = src.substring(start, curr);
    TokenType token = isKeyword.get(value);
    if(token == null) token = IDENTIFIER;
     addToken(IDENTIFIER);
  }
  private void consumeSlash() {
    if (peek() == '/') {
      while (!isEnd() && peek() != '\n')
        advance();
    } else if (peek() == '*') {
      int depth = 1;
      advance();
      while (!isEnd() && depth > 0) {
        if (peek() == '/' && peekNext() == '*') {
          depth++;
          advance();
          advance();
        } else if (peek() == '*' && peekNext() == '/') {
            depth--;
            advance();
            advance();
        } else {
          if (peek() == '\n')
            line++;
            advance();
        }
      }
      if (depth > 0) {
        Lox.error(line, "Unterminated comment");
      }
    } else
      addToken(SLASH);
  }

  private void scanToken() {
    char c = advance();

    switch (c) {
    case ')':
      addToken(RIGHT_PAREN);
      break;
    case '(':
      addToken(LEFT_PAREN);
      break;
    case '}':
      addToken(RIGHT_BRACE);
      break;
    case '{':
      addToken(LEFT_BRACE);
      break;
    case ',':
      addToken(COMMA);
      break;
    case '.':
      addToken(DOT);
      break;
    case ';':
      addToken(SEMICOLON);
      break;
    case '/':
      consumeSlash();
      break;
    case '*':
      addToken(STAR);
      break;
    case '-':
      addToken(MINUS);
      break;
    case '+':
      addToken(PLUS);
      break;
    case '=':
      addToken(isNext('=') ? EQUAL_EQUAL : EQUAL);
      break;
    case '!':
      addToken(isNext('=') ? BANG_EQUAL : BANG);
      break;
    case '<':
      addToken(isNext('=') ? LESS_EQUAL : LESS);
      break;
    case '>':
      addToken(isNext('=') ? GREATER_EQUAL : GREATER);
      break;
    case '\n':
      line++;
      break;
    case ' ':
    case '\t':
      break;
    case '"':
      consumeString();
      break;
    default:
      if (isDigit(c)) {
        consumeNumber();
        break;
      } else if (isUnderScore(c) || isAlpha(c)) {
        consumeIdentifier();
        break;
      }
      /*unkwon */
      Lox.error(line, "Unexpected character");
      break;
    }
  }
}