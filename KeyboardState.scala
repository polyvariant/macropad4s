package org.polyvariant.macropad4s

case class KeyboardState(unreleased: Set[Int])

object KeyboardState {
  def apply(event: InputEvent): KeyboardState = {
    if (event.isKeyPress) {
      KeyboardState(Set(event.code))
    } else {
      KeyboardState(Set.empty[Int])
    }
  }
  
  def update(state: KeyboardState, event: InputEvent): KeyboardState = {
    if (event.isKeyPress) {
      // Add key to unreleased set
      KeyboardState(state.unreleased + event.code)
    } else if (event.isKeyRelease) {
      // Remove key from unreleased set and return current state with event
      val newState = KeyboardState(state.unreleased - event.code)
      newState
    } else {
      state
    }
  }
}