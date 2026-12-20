name: Bug Report
description: Report a crash, visual glitch, or incorrect speed reading in NetPulse.
title: "[Bug]: "
labels: ["bug"]
body:
  - type: markdown
    attributes:
      value: |
        Thanks for taking the time to report a bug! Please share as much detail as you can.
  - type: textarea
    id: description
    attributes:
      label: What happened?
      description: Clear and concise description of the bug.
    validations:
      required: true
  - type: textarea
    id: steps
    attributes:
      label: Steps to Reproduce
      placeholder: |
        1. Open NetPulse
        2. Go to Settings -> Status Bar Designer
        3. Select "..."
        4. Observe issue
    validations:
      required: true
  - type: textarea
    id: expected
    attributes:
      label: Expected Behavior
    validations:
      required: true
  - type: input
    id: device
    attributes:
      label: Device & Android Version
      placeholder: "e.g., Pixel 8, Android 15 (API 35)"
    validations:
      required: true
  - type: input
    id: app_version
    attributes:
      label: App Version
      placeholder: "e.g., 1.1.0"
    validations:
      required: true
  - type: dropdown
    id: battery
    attributes:
      label: Battery Optimization / OEM Restrictions
      options:
        - Unrestricted / Exempted
        - Optimized (Default)
        - Restricted
        - Not sure
  - type: textarea
    id: context
    attributes:
      label: Screenshots / Additional Context
      description: Attach screenshots, logs, or status bar style selected if relevant.
