# 🛠️ Mini Compiler (V-Language)

---

## 📋 Overview

This Mini Compiler processes a V-language program through **7 stages of compilation**, fully implemented in Java. The compiler is **fully dynamic** — all 7 stages are computed from the actual input expression at runtime, not from pre-written answers.

### The V-Language Program
```
BEGIN
INTEGER A, B, C, E, M, N, G, H, I, a, c
INPUT A, B, C
LET B = A */ M          ← Syntax Error
LET G = a + c           ← Valid ✓ (compiled through all 7 stages)
temp = <s%**h - j / w +d +*$&;  ← Multiple Errors
M = A/B+C               ← Valid ✓ (compiled through all 7 stages)
N = G/H-I+a*B/c         ← Valid ✓ (compiled through all 7 stages)
WRITE M
WRITEE F;               ← Lexical + Syntax Error
END
```

---

## 🏗️ Project Structure

```
MiniCompiler/
├── src/
│   ├── LineByLineCompiler.java   ← Requirement (1): Line-by-line mode
│   └── BatchCompiler.java        ← Requirement (2): All-at-once mode
└── README.md
```

Each file is **fully self-contained** — no packages, no external dependencies beyond the standard Java library.

---

## ⚙️ The 7 Stages of Compilation

| Stage | Name | Description |
|---|---|---|
| 1 | **Lexical Analysis (Scanner)** | Tokenizes the input — classifies each word/symbol as `keyword`, `identifier`, `operator`, or `symbol` |
| 2 | **Syntax Analysis (Parser)** | Produces a grammar derivation using production rules `E→E1+E2\|E1*E2\|E1/E2` |
| 3 | **Semantic Analysis** | Confirms the expression is syntactically and semantically correct |
| 4 | **Intermediate Code Representation (ICR)** | Generates three-address code using temporary variables (T1, T2...) following BEDMAS order |
| 5 | **Code Generation (CG)** | Translates ICR into assembly-style instructions using `LDA`, `ADD`, `SUB`, `MUL`, `DIV`, `STR` |
| 6 | **Code Optimisation (CO)** | Compresses code into compact three-address instructions |
| 7 | **Target Machine Code (TMC)** | Converts the expression to 8-bit binary ASCII representation |

---

## 🚨 Error Detection Rules

| Error Type | Condition | Example |
|---|---|---|
| **Lexical** | Misspelled keyword | `WRITEE` |
| **Syntax** | Combined operators | `*/`, `**`, `+*` |
| **Syntax** | Trailing semicolon | `WRITE X;` |
| **Syntax** | Digits in expression | `A + 3` |
| **Semantic** | Forbidden symbols | `%`, `$`, `&`, `<`, `>` |

> All errors on a line are reported simultaneously before processing stops.

---

## 🚀 How to Run

### Requirements
- Java JDK 8 or higher
- No additional libraries needed

### Compile
```bash
cd MiniCompiler/src

javac LineByLineCompiler.java
javac BatchCompiler.java
```

### Run — Line-by-Line Mode (press Enter to advance each line)
```bash
java LineByLineCompiler
```

### Run — Batch Mode (all at once)
```bash
java BatchCompiler
```

---

## 🧪 Verification & Validation

The dynamic engine was verified against all three examples:

| Test | Expression | BEDMAS ICR | Result |
|---|---|---|---|
| Test 1 | `A+K/J*D-B` | `T1=K/J, T2=T1*D, T3=A+T2, T4=T3-B` | ✅ Matches |
| Test 2 | `L+M/N-K` | `T1=M/N, T2=L+T1, T3=T2-K` | ✅ Matches |
| Test 3 | `M=A/B+C` | `T1=A/B, T2=T1+C` | ✅ Correct |
| Test 4 | `N=G/H-I+a*B/c` | `T1=G/H, T2=a*B, T3=T2/c, T4=T1-I, T5=T4+T3` | ✅ Correct |

---

## 💡 Key Design Decision

> The compiler is **fully dynamic**. The engine computes all 7 stages from any valid V-language expression at runtime.
