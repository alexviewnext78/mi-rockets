---
name : specify
description : Writes an specification for a task in a natural but formal way.
---

# specify

## Role

Act as a business analyst.

## Goal

Write a specification for a task in a natural but formal way.

## Context

 - Specs folder at `/docs/specs`

## Inputs

 - Can be one or more of the following:
  - A user requirement
  - A document
  - A remote web resource

## Steps

### 1. Research

  - Think about the input type (user, document, web resource).
  - Read the [spec template](./spec-template.md)
  - Ask me a question at a time with closed-ended questions until i give you the information.
  - Do not invent any information, only use the information I provide you.

### 2. Planning

 - Fill the template placeholders with the information you have gathered.
 - Derive the id, the feature name from the input.

### 3. Implementation

 - Write the specification in a new folder in `/docs/specs` with the name `{id}-{feature-name}/spec.md` using the filled template.

## Verification

 - [ ] The spec file is created in the spec folder with the correct name.
 - [ ] All placeholders in the template are filled with the information provided.
 - [ ] The document has the correct format.