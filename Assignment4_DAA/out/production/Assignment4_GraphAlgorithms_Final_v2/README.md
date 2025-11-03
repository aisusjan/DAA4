
Assignment4_GraphAlgorithms_Final_v2
===================================

Contents:
- GraphAlgorithms.java  (Java implementation)
- datasets/json/        (original generated JSON datasets)
- datasets/txt/         (edge-list .txt files ready for Java input)
- datasets/results_summary.csv  (Python prototype results)
- Report_Clean.pdf      (final clean academic report)
- README.md             (this file)

How to compile:
---------------
javac GraphAlgorithms.java

How to run:
-----------
1) Run built-in example:
   java GraphAlgorithms

2) Run on a single dataset (edge-list .txt):
   java GraphAlgorithms datasets/txt/01_small_6n_9m_src5.txt

3) Run CSV mode (process all .txt files in folder and save results):
   java GraphAlgorithms --csv-output datasets/txt results_java.csv

Notes:
- Ensure you run commands from the project root (where GraphAlgorithms.java is located).
- Java 11+ is recommended.
