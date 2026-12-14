# Reference Control

Use this reference when one or more images are supplied to guide identity, pose, wardrobe, composition, camera, lighting, or style.

## 1. Assign Every Reference a Job

Never treat "reference image" as a single undifferentiated instruction.

Represent each input as:

```text
Reference A
roles: identity, face

Reference B
roles: hairstyle

Reference C
roles: pose, body orientation

Reference D
roles: composition, camera distance

Reference E
roles: lighting, medium
```

Only carry information that belongs to the assigned role.

## 2. Identity Reference

Preserve stable identity features while allowing the new moment to alter transient state.

Preserve:
- face shape
- eye geometry
- nose geometry
- mouth shape
- jawline
- facial proportions
- hairline
- distinguishing stable features

Allow to change:
- expression
- gaze
- light direction
- wetness
- hair arrangement
- temporary skin redness
- makeup state
- environmental reflections

Goal:

> Same identity, new moment.

## 3. Pose Reference

Extract:
- center of gravity
- shoulder-to-hip relationship
- torso rotation
- arm direction
- leg direction
- head angle
- gaze direction
- contact points
- weight-bearing limb

Then reinterpret the pose as a living action.

Avoid rigidly reproducing an exact frozen pose when the target is candid photography. Preserve the biomechanics while adding a plausible before-and-after motion state.

## 4. Composition Reference

Extract:
- camera height
- subject-to-camera distance
- lens impression
- subject placement
- negative space
- foreground / midground / background balance
- body crop
- perspective
- dominant lines

Do not copy the original subject, clothing, identity, or location unless those roles were separately assigned.

## 5. Style Reference

Extract rendering behavior rather than semantic content:

- exposure
- contrast
- dynamic range
- color temperature
- grain / noise
- highlight roll-off
- shadow rendering
- flash behavior
- lens softness
- halation
- bloom
- flare
- framing looseness
- focus behavior

A style reference does not automatically provide identity, wardrobe, pose, or scene.

## 6. Multiple Identity References

For several people:

```text
Reference A -> Person A -> Identity Anchor A
Reference B -> Person B -> Identity Anchor B
Reference C -> Person C -> Identity Anchor C
```

Never average faces together.

Preserve visual distinction through:
- face geometry
- hair
- body proportions
- wardrobe silhouette
- accessories
- depth placement
- behavior

## 7. Identity + Character Binding

When a real-person reference is combined with a fictional-character request:

```text
face / identity <- reference image
character DNA <- named character
wardrobe <- translated for target scene
expression / action <- target event
lighting <- target scene
```

The person remains the referenced person. The character supplies design language, not a replacement face.

## 8. Conflict Resolution

If two references conflict, preserve the role hierarchy rather than blending everything.

Example:

```text
A = identity
B = hairstyle
C = pose
```

If A has long hair and B has short hair, preserve A's face but use B's hairstyle because hairstyle was explicitly delegated to B.

## 9. Reference Preflight

Before generation:
- each reference has one or more explicit roles
- identity roles do not overlap accidentally
- no two people share the same Identity Anchor
- pose does not overwrite identity
- composition does not overwrite scene
- style does not overwrite semantic content
- character DNA is bound to the intended person only
