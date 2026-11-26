# 002 Rocket Fleet spec

## Problem definition

### User stories

- As a user, I want to **view a list of rockets in the fleet** so that I can see the status of each rocket and its health
- As a user, I want to **add a new rocket to the fleet** so that I can track the status of each rocket and its health
- As a user, I want to **update the details of an existing rocket** so that I can update the status of each rocket and its healthe
- As a user, I want to **deactivate a rocket from the fleet** so that I can remove it form the list

### Business rules 

> RuleSpeak format.

- If a rocket is in the fleet, it must be listed in the fleet.
- A rocket must have a name, a serial number, a capacity, a range and a status to be considered part of the fleet.
-The capacity must be integer and less than 10
- The range must be one of the following: "Earth orbit", "Moon" or "Mars"

### Out of scope

- No need to check user roles and permissions
- No other technical data about the rockets is needed

## Solution overview

### Data model

- **Rocket**: A rocket of the fleet
    - name: string
    - serial_number: string
    - capacity: integer (1..9)
    - range: enum [earth Orbit, The moon, Mars]
    - status: enum [Active, Inactive]

### Backend API

 - **get /api/rockets**: Returns a list of all rockets in the fleet
 - **post /api/rockets**: Adds a new rocket to the fleet
 - **put /api/rockets/{id}**: Updates the details of an existing rocket
 - **delete /api/rockets/{id}**: Removes a rocket from the fleet

- Validate the request body against the data model
- Return the standard RESTfull codes: 200, 201, 400, 404, 500
- Sanitize the input data to prevent SQL injection and other security vulnerabilities before saving it to the database

### Frontend app

 - Display a list of all rockets in the fleet at the front page
 - Allow the user to add a new rocket to the fleet
 - Allow the user to update the details of an existing rocket
 - Allow the user to deactivate a rocket from the fleet
 - Keep the user informed about the status of operation via toast messages

## Verification criteria

- [] **AC-002.1** - WHEN the user visits the front page, THEN they should see a list of all rockets in the fleet
- [] **AC-002.2** - WHEN the user adds a new rocket to the fleet, THEN they should see the new rocket in the list
- [] **AC-002.3** - WHEN the user updates the details of an existing rocket, THEN they should see the updated details in the list
- [] **AC-002.4** - WHEN the user deactivates a rocket from the fleet, THEN they should not see the rocket in the list
- [] **AC-002.5** - WHEN the user tries to add a rocket with invalid details, THEN they should see an error message
- [] **AC-002.6** - WHEN the user tries to update a rocket with invalid details, THEN they should see an error message
- [] **AC-002.7** - WHEN the user tries to deactivate a rocket that does not exist, THEN they should see an error message
