package com.lkzjeep.ds4pad

class ControllerState {
    var lx = 128
    var ly = 128
    var rx = 128
    var ry = 128
    var l2 = 0
    var r2 = 0
    var hat = 8
    var square = false
    var cross = false
    var circle = false
    var triangle = false
    var l1 = false
    var r1 = false
    var share = false
    var options = false
    var l3 = false
    var r3 = false
    var ps = false

    fun copyFrom(o: ControllerState) {
        lx = o.lx
        ly = o.ly
        rx = o.rx
        ry = o.ry
        l2 = o.l2
        r2 = o.r2
        hat = o.hat
        square = o.square
        cross = o.cross
        circle = o.circle
        triangle = o.triangle
        l1 = o.l1
        r1 = o.r1
        share = o.share
        options = o.options
        l3 = o.l3
        r3 = o.r3
        ps = o.ps
    }
}
