package com.capeops.engine
object InterceptionRules {
 /** One hidden d20 per journey; faces 1–4 are exactly 20%. It is never shown as a player roll. */
 fun intercepted(face: Int): Boolean {require(face in 1..20);return face<=4}
}
