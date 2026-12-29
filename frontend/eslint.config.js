import js from "@eslint/js";
import reactHooks from "eslint-plugin-react-hooks";
import { defineConfig, globalIgnores } from "eslint/config";
import globals from "globals";

const ARROW_FUNCTION_MESSAGE =
  "Write a component as an arrow function: const TaskRow = () => { ... }";
const PASCAL_CASE_MESSAGE =
  "Give a component a PascalCase name, such as TaskRow.";
const FETCH_MESSAGE =
  "Only files in src/api/ talk to the server. Add a function there.";

const COMPONENT_RULES = [
  {
    selector: "FunctionDeclaration, FunctionExpression, ClassDeclaration",
    message: ARROW_FUNCTION_MESSAGE,
  },
  {
    selector:
      "VariableDeclarator[id.name!=/^[A-Z][A-Za-z0-9]*[a-z][A-Za-z0-9]*$/] > ArrowFunctionExpression:has(JSXElement, JSXFragment)",
    message: PASCAL_CASE_MESSAGE,
  },
  {
    selector: "ExportDefaultDeclaration > ArrowFunctionExpression",
    message: PASCAL_CASE_MESSAGE,
  },
];

export default defineConfig([
  globalIgnores(["dist/"]),
  js.configs.recommended,
  reactHooks.configs.flat.recommended,
  {
    files: ["**/*.{js,jsx}"],
    languageOptions: {
      globals: globals.browser,
      parserOptions: { ecmaFeatures: { jsx: true } },
    },
  },
  {
    files: ["src/**/*.jsx"],
    rules: { "no-restricted-syntax": ["error", ...COMPONENT_RULES] },
  },
  {
    files: ["src/**/*.jsx"],
    ignores: ["**/*.test.jsx"],
    // 99 lines at most, so that a component stays under 100.
    rules: { "max-lines-per-function": ["error", { max: 99 }] },
  },
  {
    files: ["src/**/*.{js,jsx}"],
    ignores: ["src/api/**"],
    rules: {
      "no-restricted-globals": [
        "error",
        { name: "fetch", message: FETCH_MESSAGE },
      ],
      "no-restricted-properties": [
        "error",
        { object: "window", property: "fetch", message: FETCH_MESSAGE },
        { object: "globalThis", property: "fetch", message: FETCH_MESSAGE },
      ],
    },
  },
]);
