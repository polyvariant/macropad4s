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
    if (event.isKeyRelease) {
      println(s"Removing $event to state")
      KeyboardState(state.unreleased - event.code)
    } else if (event.isKeyPress) {
      println(s"Adding $event to state")
      KeyboardState(state.unreleased + event.code)
    } else state
  }
}