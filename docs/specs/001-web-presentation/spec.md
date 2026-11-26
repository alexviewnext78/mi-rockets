# {001} {Feature name} Spec

## Problem definition

### User stories

- As a user, I want to **{goal}** so that {reason or benefit}.

### Business rules

> RuleSpeak format.

- A {subject} must {constraint}.
- A {subject} must not {constraint}.
- A {subject} may {action} if {condition}.
- A {subject} is always {definition/property}.
- A {subject} must be considered {status} if {condition}.


### Out of scope

## Solution overview

### Data model

### Backend API

- Validate the request body against the data model
- Return the standard RESTfull codes: 200, 201, 400, 404, 500
- Sanitize the input data to prevent SQL injection and other security vulnerabilities before saving it to the database

### Frontend app

## Verification criteria

