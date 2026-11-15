package com.capeops.engine
object InterceptionRules {
 /** One hidden d20 per journey; faces 1–2 are exactly 10%. It is never shown as a player roll. */
 fun intercepted(face: Int): Boolean {require(face in 1..20);return face<=2}
}
