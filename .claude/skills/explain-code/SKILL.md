---
name: explain-code
description: Explains one file in simple words, then asks three Java interview questions about it. Use it when the user asks what a file does or wants to practise for a Java interview.
argument-hint: "[file]"
---

# Explain a file

The file: $ARGUMENTS

If no file is named above, ask which one. Only read. Do not change any file.

## 1. Explain it

Read the whole file and the code it works with. Then explain it for a beginner:

1. What it does, in one or two sentences.
2. Where it fits: what calls it, and what it calls.
3. How it works, step by step, with line numbers. Explain each new word the first time, such as `@Service` or `BlockingQueue`.
4. Why it is built this way, and what would go wrong without it.

Use one small example with real values, such as a task that was due yesterday. Keep it short.

## 2. Ask three Java interview questions

Ask three questions that an interviewer could ask about this file: an easy one, a medium one and a hard one.

- Each question is about something that is really in the file, such as streams, threads or transactions.
- If it is not a Java file, ask about the Java code it works with.
- Ask one question at a time and wait for the answer.
- After each answer, say what was right and what was missing. Then give a short model answer.
