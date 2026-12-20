name: Feature Request
description: Suggest a new status bar style, metric, or UI improvement for NetPulse.
title: "[Feature]: "
labels: ["enhancement"]
body:
  - type: textarea
    id: problem
    attributes:
      label: Problem or Opportunity
      description: What problem does this feature solve or what workflow would it improve?
    validations:
      required: true
  - type: textarea
    id: solution
    attributes:
      label: Proposed Solution
      description: Describe how you'd like the feature to look and behave.
    validations:
      required: true
  - type: dropdown
    id: area
    attributes:
      label: Area of the App
      options:
        - Status Bar & Notification
        - Dashboard & Waveform
        - Data Usage & Stats
        - History & Diagnostics
        - Settings & Theme
        - Accessibility / Navigation
        - Other
  - type: textarea
    id: alternatives
    attributes:
      label: Alternatives Considered
      description: Optional notes on other approaches or apps you've tried.
