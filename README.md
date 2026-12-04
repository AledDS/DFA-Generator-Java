# Deterministic Finite Automaton (DFA) Generator in Java

Hand-crafted **Deterministic Finite Automaton (DFA) generator** in **Java** that takes a regular expression description as input, computes the corresponding DFA using the **dotted regular expressions** algorithm (*expresiones regulares punteadas*), and generates a standalone `.java` source file implementing the resulting DFA.

The project covers the front-end and generation pipeline from scratch, including lexical analysis, syntax analysis, semantic analysis and its supporting data structures, DFA construction from dotted regular expressions, and target `.java` code generation.

## Architecture & Pipeline

The codebase is organized into five main packages:

* `lexer` — Lexical analyzer (tokenization of the regular expression specification).
* `parser` — Syntax analyzer building the representation/AST of the regular expression.
* `ast` — Syntax tree / structural representations of expressions and constructs.
* `compiler` — Semantic analysis, supporting data structures, dotted regular expression DFA construction, and `.java` code generation.
* `afd` — Deterministic Finite Automaton model / generated DFA runtime support.

## Repository Contents

* `src/` — Java source files across `afd`, `ast`, `compiler`, `lexer`, and `parser`.
* `lib/` — Required external libraries/JARs (if applicable).
* `[examples/ or docs/]` — Sample input specifications, generated `.java` DFA files, and/or lexical specification diagram.

*(Generated build outputs and IDE metadata such as `bin/` and `.settings/` are excluded via `.gitignore`.)*

## Usage

1. Import or compile the Java project in your IDE or command line (ensuring `src/` and any dependencies in `lib/` are on the classpath).
2. Provide an input regular expression specification file/input following the expected lexical and syntactic rules.
3. Run the generator to produce the output `.java` file implementing the computed DFA.

## Attribution & License

* **Course Base & Copyright Notice:** The initial project skeleton/base includes a copyright notice by **Francisco José Moreno Velo** (University of Huelva — *Procesadores de Lenguaje / Compilador del lenguaje Tinto*), permitting redistribution and modification subject to retaining the copyright notice, conditions, and disclaimer (BSD 3-Clause style).
* **Authorship:** Developed as a university assignment implementing the lexical, syntactic, and semantic phases, semantic data structures, dotted regular expression DFA algorithm, and `.java` code generator.
* **Language Note:** Source code, comments, and identifiers follow the original academic codebase conventions (largely in Spanish).