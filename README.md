# BoilerPlan

A terminal study planner for tracking assignments and deadlines.

## Goal

Students have trouble keeping track of assignments and deadlines from different
classes even with Brightspace. BoilerPlan is a study planner that makes it easier
to see upcoming assignments and stay organized.

## How It Works

You run BoilerPlan in the terminal and pick what to do from a menu. It keeps a list
of your assignments and lets you add them, sort them by due date, and mark them done.
It saves the list to a CSV file so it's still there next time. It can also pull
assignments from a Brightspace calendar link, and export your list to an `.ics` file
you can add to a calendar app.

![System diagram](docs/system-diagram.png)

## Tech stack

- Java 27
- CSV file for storage
- iCal4j and HttpClient for the Brightspace import
- java.time for dates

## How to build and run

The iCal4j jars live in `lib/`, so they go on the classpath.

Compile and run:

```
javac -cp "lib/*" src/*.java
java -cp "src:lib/*" Main
```

When it runs, it shows a menu. Type the number of what you want to do and press enter:

```
Welcome to BoilerPlan, an assignment tracker.

What would you like to do?
  1. Add an assignment
  2. Mark an assignment done / not done
  3. Edit an assignment
  4. Delete an assignment
  5. Show all assignments
  6. Show unfinished only
  7. Import from Brightspace
  8. Save and quit
Choose 1-8: 1
Name: Math HW
Due date (YYYY-MM-DD): 2026-12-10
Added Math HW.
```

Choosing 8 saves your assignments to `assignments.csv` and exports them to
`my-assignments.ics`, which you can subscribe to in a calendar app. Your
assignments are loaded back the next time you run it.

Run a test the same way:

```
javac -cp "lib/*" src/*.java tests/*.java
java -cp "src:tests:lib/*" PlannerTest
```

## Roadmap

MVP:

- [x] Add and view assignments
- [x] Sort assignments by due date
- [x] Mark assignments as done
- [x] Save and load assignments from a CSV file
- [x] Import assignments from a Brightspace calendar link

Beyond the MVP:

- [x] Export assignments to a calendar subscription file (.ics)
- [ ] Automatically refresh Brightspace assignments
- [ ] Sync with Google or Outlook Calendar
- [ ] Use AI to find assignments in a syllabus

## Demo

Video walkthrough: https://youtu.be/6XoaQI_DSqI
