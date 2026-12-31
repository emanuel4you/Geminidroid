package com.ihad.geminidroid.widget

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.os.*
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.SoundEffectConstants
import com.google.android.material.imageview.ShapeableImageView
import com.ihad.geminidroid.R
import com.ihad.geminidroid.timer.RepeatTimer
import com.ihad.geminidroid.timer.TimeoutTimer
import com.ihad.geminidroid.widget.SoftDpad.Companion.Action.*
import com.ihad.geminidroid.widget.SoftDpad.DpadListener
import kotlin.math.abs
import kotlin.math.tan


/**
 * A widget that imitates a Dpad that would float on top of the UI. Dpad
 * is being simulated as a touch area that recognizes slide gestures or taps
 * for OK.
 *
 *
 * Make sure you set up a [DpadListener] to handle the events.
 *
 *
 * To position the dpad on the screen, use `paddingTop` or
 * `PaddingBottom`. If you use `PaddingBottom`, the widget will be
 * aligned on the bottom of the screen minus the padding.
 *
 */

class SoftDpad(context: Context, attrs: AttributeSet?) : RepeatTimer.OnRepeaterTimeoutListener, TimeoutTimer.OnTimeoutListener, ShapeableImageView(context, attrs) {

    private val tag = javaClass.simpleName //"MainActivity"
    private val shortPressTimer by lazy { TimeoutTimer(this,500L) }
    private val repeatTimer by lazy { RepeatTimer(this,200L) }
    private var keyHold = false

    /**
     * Interface that receives the commands.
     */
    interface DpadListener {
        /**
         * Called when the Dpad was clicked.
         */
        fun onDpadClick(gpKey: String, pressed: Boolean)

        fun onDpadLongClick(gpKey: String, pressed: Boolean)

    }

    /**
     * Coordinates of the center of the Dpad in its initial position.
     */
    private var centerX = 0
    private var centerY = 0

    /**
     * Current dpad image offset.
     */
    private val offsetX = 0
    private val offsetY = 0

    /**
     * Radius of the Dpad's touchable area.
     */
    private var radiusTouchable = 0

    /**
     * Radius of the area around touchable area where events get caught and ignored.
     */
    private var radiusIgnore = 0

    /**
     * Percentage of half of drawable's width that is the radius.
     */
    private var radiusPercent = 0f

    /**
     * OK area expressed as percentage of half of drawable's width.
     */
    private var radiusPercentOk = 0f

    /**
     * Radius of the area handling events, should be &gt;= `radiusPercent`
     */
    private var radiusPercentIgnore = 0f

    /**
     * Coordinates of the first touch event on a sequence of movements.
     */
    private var originTouchX = 0
    private var originTouchY = 0

    /**
     * Touch bounds.
     */
    private var clickRadiusSqr = 0

    /**
     * `true` if the Dpad is capturing the events.
     */
    private var isDpadFocused = false

    /**
     * Action in which the DPad is, or `null` if idle.
     */
    private var dPadAction: Action? = null
    private var listener: DpadListener? = null

    private fun initialize() {
        isDpadFocused = false
        scaleType = ScaleType.CENTER_INSIDE
        dPadAction = IDLE
        setImageClickedTo(IDLE)
    }

    fun setDpadListener(listener: DpadListener?) {
        this.listener = listener
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        prepare()
    }

    /**
     * Initializes the widget. Must be called after the view has been inflated.
     */
    private fun prepare() {
        val w = width - paddingLeft - paddingRight
        radiusTouchable = (radiusPercent * w / 200).toInt()
        radiusIgnore = (radiusPercentIgnore * w / 200).toInt()
        centerX = width / 2
        centerY = height / 2
        clickRadiusSqr = (radiusPercentOk * w / 200).toInt()
        clickRadiusSqr *= clickRadiusSqr
        center()
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        val x = event.x.toInt()
        val y = event.y.toInt()
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                Log.d(tag,"onTouchEvent: MotionEvent.ACTION_DOWN")

                if (isEventOutsideIgnoredArea(x, y)) {
                    Log.d(tag,"onTouchEvent: isEventOutsideIgnoredArea")
                    return false
                }

                if (!isEventInsideTouchableArea(x, y)) {
                    Log.d(tag,"onTouchEvent: !isEventInsideTouchableArea")
                    return true
                }

                handleActionDown(x, y)
                return true
            }
            MotionEvent.ACTION_MOVE -> if ((isDpadFocused) && !isEventOutside(x, y, radiusTouchable)) {
                handleActionMove(x, y)
                return true
            }
            MotionEvent.ACTION_UP -> if (isDpadFocused) {
                Log.d(tag,"onTouchEvent: MotionEvent.ACTION_UP")
                handleActionUp(x, y)
            }
        }
        return false
    }

    @Suppress("DEPRECATION")
    private fun vibrate() {
        val vibrator: Vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
        } else {
            vibrator.vibrate(10)
        }
        playSound()
    }

    private fun handleActionDown(x: Int, y: Int) {
        Log.d(tag, "handleActionDown")
        dPadAction = IDLE
        isDpadFocused = true
        originTouchX = x
        originTouchY = y
        keyHold = true

        val currentAction = getAction(x, y)

        shortPressTimer.start()
        onDpadAction(currentAction, false, longpress = false)
    }

    private fun handleActionMove(x: Int, y: Int) {
        val dx = x - originTouchX
        val dy = y - originTouchY
        val move = getDirection(dx, dy)

        Log.d(tag,"handleActionMove: move: "+move.gpKey)

        if (move.isMove && dPadAction!!.isMove && move != CENTER) {
            if (shortPressTimer.isTicking) {
                Log.d(tag,"handleActionMove: shortPressTimer.isTicking")
                setImageClickedTo(move)
                sendEvent(move, pressed = false, feedback = true)
                dPadAction = move
            } else {
                Log.d(tag,"handleActionMove: repeat")
                //sendEvent(dPadAction, pressed = true, feedback = false)
                if (keyHold) {
                    if (!repeatTimer.isTicking) {
                        sendEvent(dPadAction, pressed = true, feedback = false)
                        repeatTimer.start()
                    }
                }
            }
        }
    }

    private fun handleActionUp(x: Int, y: Int) {
        Log.d(tag,"handleActionUp")
        keyHold = false
        val feedback = true
        setImageClickedTo(IDLE)

        val currentAction = getAction(x, y)

        Log.d(tag,"handleActionUp: short Press")

        if (currentAction.isMove) {
            Log.d(tag,"handleActionUp: currentAction.isMove")

            if (dPadAction!!.isMove) {
                Log.d(tag,"handleActionUp: dPadAction!!.isMove")

                if (shortPressTimer.isTicking) {
                    shortPressTimer.cancel()
                    sendEvent(dPadAction, true, feedback)
                }
                else {
                    repeatTimer.cancel()
                }
            }
        }
        else {
            Log.d(tag,"handleActionUp: not currentAction.isMove")
            if (currentAction == dPadAction) {
                Log.d(tag,"handleActionUp: currentAction == dPadAction")
                if (shortPressTimer.isTicking) {
                    shortPressTimer.cancel()
                    onDpadAction(currentAction, true, longpress = false)
                }
                else {
                    onDpadAction(currentAction, true, longpress = true)
                }
            }
        }
        center()
    }

    /**
     * Centers the Dpad.
     */
    private fun center() {
        isDpadFocused = false
        dPadAction = IDLE
    }

    /**
     * Quickly dismiss a touch event if it's not in a square around the idle
     * position of the Dpad.
     *
     *
     * May return `false` for an event outside the DPad.
     *
     * @param x x-coordinate form the top left of the screen
     * @param y y-coordinate form the top left of the screen
     * @param r radius of the circle we are testing
     * @return `true` if event is outside the Dpad
     */
    private fun quickDismissEvent(x: Int, y: Int, r: Int): Boolean {
        return x < centerX - r || x > centerX + r || y < centerY - r || y > centerY + r
    }

    /**
     * Returns `true` if the touch event is outside a circle centered on the
     * idle position of the Dpad and of a given radius
     *
     * @param x x-coordinate of the touch event form the top left of the screen
     * @param y y-coordinate of the touch event form the top left of the screen
     * @param r radius of the circle we are testing.
     * @return `true` if event is outside designated zone
     */
    private fun isEventOutside(x: Int, y: Int, r: Int): Boolean {
        if (quickDismissEvent(x, y, r)) {
            return true
        }
        val dx = (x - centerX) * (x - centerX)
        val dy = (y - centerY) * (y - centerY)
        return dx + dy > r * r
    }
/*
    /**
     * Returns `true` if the touch event is outside a circle centered on the
     * idle position of the Dpad and of a given radius
     *
     * @param x x-coordinate of the touch event form the top left of the screen
     * @param y y-coordinate of the touch event form the top left of the screen
     * @param r radius of the circle we are testing.
     * @return `true` if event is outside designated zone
     */
    private fun isEventOutsideMenu(x: Int, y: Int, r: Int): Boolean {
        if (quickDismissEvent(x, y, r)) {
            return true
        }
        val radius = r * 16 / 100
        val dx = (x - width + radius) * (x - width + radius)
        val dy = (y - radius) * (y - radius)
        return dx + dy > radius * radius
    }

    /**
     * Returns `true` if the touch event is outside a circle centered on the
     * idle position of the Dpad and of a given radius
     *
     * @param x x-coordinate of the touch event form the top left of the screen
     * @param y y-coordinate of the touch event form the top left of the screen
     * @param r radius of the circle we are testing.
     * @return `true` if event is outside designated zone
     */
    private fun isEventOutsideInfo(x: Int, y: Int, r: Int): Boolean {
        if (quickDismissEvent(x, y, r)) {
            return true
        }
        val radius = r * 16 / 100
        val dx = (x - radius) * (x - radius)
        val dy = (y - radius) * (y - radius)
        return dx + dy > radius * radius
    }

    /**
     * Returns `true` if the touch event is outside a circle centered on the
     * idle position of the Dpad and of a given radius
     *
     * @param x x-coordinate of the touch event form the top left of the screen
     * @param y y-coordinate of the touch event form the top left of the screen
     * @param r radius of the circle we are testing.
     * @return `true` if event is outside designated zone
     */
    private fun isEventOutsideAudio(x: Int, y: Int, r: Int): Boolean {
        if (quickDismissEvent(x, y, r)) {
            return true
        }
        val radius = r * 16 / 100
        val dx = (x - radius) * (x - radius)
        val dy = (y - height + radius) * (y - height + radius)
        return dx + dy > radius * radius
    }

    /**
     * Returns `true` if the touch event is outside a circle centered on the
     * idle position of the Dpad and of a given radius
     *
     * @param x x-coordinate of the touch event form the top left of the screen
     * @param y y-coordinate of the touch event form the top left of the screen
     * @param r radius of the circle we are testing.
     * @return `true` if event is outside designated zone
     */
    private fun isEventOutsidePvr(x: Int, y: Int, r: Int): Boolean {
        if (quickDismissEvent(x, y, r)) {
            return true
        }
        val radius = r * 16 / 100
        val dx = (x - width + radius) * (x - width + radius)
        val dy = (y - height + radius) * (y - height + radius)
        return dx + dy > radius * radius
    }
*/
    /**
     * Returns `true` if the touch event is outside a circle centered on the
     * idle position of the Dpad and of a given radius
     *
     * @param x x-coordinate of the touch event form the top left of the screen
     * @param y y-coordinate of the touch event form the top left of the screen
     * @param r radius of the circle we are testing.
     * @return `true` if event is outside designated zone
     */
    private fun isEventOutsideRight(x: Int, y: Int, r: Int): Boolean {
        if (quickDismissEvent(x, y, r)) {
            return true
        }

        val dx = (x - centerX)
        val dy = (y - centerY)

        return dx < dy || dx < -dy || isEventOutside(x, y, radiusTouchable)
    }

    /**
     * Returns `true` if the touch event is outside a circle centered on the
     * idle position of the Dpad and of a given radius
     *
     * @param x x-coordinate of the touch event form the top left of the screen
     * @param y y-coordinate of the touch event form the top left of the screen
     * @param r radius of the circle we are testing.
     * @return `true` if event is outside designated zone
     */
    private fun isEventOutsideLeft(x: Int, y: Int, r: Int): Boolean {
        if (quickDismissEvent(x, y, r)) {
            return true
        }

        val dx = (x - centerX)
        val dy = (y - centerY)

        return dx > dy || dx > -dy || isEventOutside(x, y, radiusTouchable)
    }

    /**
     * Returns `true` if the touch event is outside a circle centered on the
     * idle position of the Dpad and of a given radius
     *
     * @param x x-coordinate of the touch event form the top left of the screen
     * @param y y-coordinate of the touch event form the top left of the screen
     * @param r radius of the circle we are testing.
     * @return `true` if event is outside designated zone
     */
    private fun isEventOutsideUp(x: Int, y: Int, r: Int): Boolean {
        if (quickDismissEvent(x, y, r)) {
            return true
        }

        val dx = (x - centerX)
        val dy = (y - centerY)

        return dx < dy || dx > -dy || isEventOutside(x, y, radiusTouchable)
    }

    /**
     * Returns `true` if the touch event is outside a circle centered on the
     * idle position of the Dpad and of a given radius
     *
     * @param x x-coordinate of the touch event form the top left of the screen
     * @param y y-coordinate of the touch event form the top left of the screen
     * @param r radius of the circle we are testing.
     * @return `true` if event is outside designated zone
     */
    private fun isEventOutsideDown(x: Int, y: Int, r: Int): Boolean {
        if (quickDismissEvent(x, y, r)) {
            return true
        }

        val dx = (x - centerX)
        val dy = (y - centerY)

        return dx > dy || dx < -dy || isEventOutside(x, y, radiusTouchable)
    }

    /**
     * Returns `true` if the touch event is outside the Ok Button touchable area
     * where the Dpad handles events.
     *
     * @param x x-coordinate form the top left of the screen
     * @param y y-coordinate form the top left of the screen
     * @return `true` if outside
     */
    private fun isEventInsideOkArea(x: Int, y: Int): Boolean {
        return !isEventOutside(x, y, 40 * radiusTouchable / 100)
    }
/*
    /**
     * Returns `true` if the touch event is outside the Ok Button touchable area
     * where the Dpad handles events.
     *
     * @param x x-coordinate form the top left of the screen
     * @param y y-coordinate form the top left of the screen
     * @return `true` if outside
     */
    private fun isEventInsideMenuArea(x: Int, y: Int): Boolean {
        return !isEventOutsideMenu(x, y, radiusTouchable)
    }

    /**
     * Returns `true` if the touch event is outside the Ok Button touchable area
     * where the Dpad handles events.
     *
     * @param x x-coordinate form the top left of the screen
     * @param y y-coordinate form the top left of the screen
     * @return `true` if outside
     */
    private fun isEventInsideInfoArea(x: Int, y: Int): Boolean {
        return !isEventOutsideInfo(x, y, radiusTouchable)
    }

    /**
     * Returns `true` if the touch event is outside the Ok Button touchable area
     * where the Dpad handles events.
     *
     * @param x x-coordinate form the top left of the screen
     * @param y y-coordinate form the top left of the screen
     * @return `true` if outside
     */
    private fun isEventInsideAudioArea(x: Int, y: Int): Boolean {
        return !isEventOutsideAudio(x, y, radiusTouchable)
    }

    /**
     * Returns `true` if the touch event is outside the Ok Button touchable area
     * where the Dpad handles events.
     *
     * @param x x-coordinate form the top left of the screen
     * @param y y-coordinate form the top left of the screen
     * @return `true` if outside
     */
    private fun isEventInsidePvrArea(x: Int, y: Int): Boolean {
        return !isEventOutsidePvr(x, y, radiusTouchable)
    }

    /**
     * Returns `true` if the touch event is outside the Left Button touchable area
     * where the Dpad handles events.
     *
     * @param x x-coordinate form the top left of the screen
     * @param y y-coordinate form the top left of the screen
     * @return `true` if outside
     */
*/
    private fun isEventInsideLeftArea(x: Int, y: Int): Boolean {
        return !isEventOutsideLeft(x, y, radiusTouchable)
    }

    /**
     * Returns `true` if the touch event is outside the Right Button touchable area
     * where the Dpad handles events.
     *
     * @param x x-coordinate form the top left of the screen
     * @param y y-coordinate form the top left of the screen
     * @return `true` if outside
     */

    private fun isEventInsideRightArea(x: Int, y: Int): Boolean {
        return !isEventOutsideRight(x, y, radiusTouchable)
    }

    /**
     * Returns `true` if the touch event is outside the Up Button touchable area
     * where the Dpad handles events.
     *
     * @param x x-coordinate form the top left of the screen
     * @param y y-coordinate form the top left of the screen
     * @return `true` if outside
     */

    private fun isEventInsideUpArea(x: Int, y: Int): Boolean {
        return !isEventOutsideUp(x, y, radiusTouchable)
    }

    /**
     * Returns `true` if the touch event is outside the Down Button touchable area
     * where the Dpad handles events.
     *
     * @param x x-coordinate form the top left of the screen
     * @param y y-coordinate form the top left of the screen
     * @return `true` if outside
     */

    private fun isEventInsideDownArea(x: Int, y: Int): Boolean {
        return !isEventOutsideDown(x, y, radiusTouchable)
    }

    /**
     * Returns `true` if the touch event is outside the touchable area
     * where the Dpad handles events.
     *
     * @param x x-coordinate form the top left of the screen
     * @param y y-coordinate form the top left of the screen
     * @return `true` if outside
     */
    private fun isEventOutsideIgnoredArea(x: Int, y: Int): Boolean {
        /*
        val a = isEventInsideMenuArea(x,y)
        val b = isEventInsideInfoArea(x,y)
        val c = isEventInsideAudioArea(x,y)
        val d = isEventInsidePvrArea(x,y)
        */
        /*
        return isEventInsideMenuArea(x,y) &&
                isEventInsideInfoArea(x,y) &&
                isEventInsideAudioArea(x,y) &&
                isEventInsidePvrArea(x,y) &&
                isEventOutside(x, y, radiusIgnore)

         */
        return isEventOutside(x, y, radiusIgnore)

    }

    /**
     * Returns `true` if the touch event is outside the area where the Dpad
     * is when idle, the touchable area.
     *
     * @param x x-coordinate form the top left of the screen
     * @param y y-coordinate form the top left of the screen
     * @return `true` if outside
     */
    private fun isEventInsideTouchableArea(x: Int, y: Int): Boolean {
        /*
        return isEventInsideMenuArea(x,y) ||
                isEventInsideInfoArea(x,y) ||
                isEventInsideAudioArea(x,y) ||
                isEventInsidePvrArea(x,y) ||
                !isEventOutside(x, y, radiusTouchable)

         */
        return !isEventOutside(x, y, radiusTouchable)
    }

    /**
     * Returns `true` if the dpad has moved enough from its idle position to
     * stop being interpreted as a click.
     *
     * @param dx movement along the x-axis from the idle position
     * @param dy movement along the y-axis from the idle position
     * @return `true` if not a click event
     */
    private fun isClick(dx: Int, dy: Int): Boolean {
        return dx * dx + dy * dy < clickRadiusSqr
    }

    /**
     * Returns a action for the movement.
     *
     * @param dx x-coordinate form the idle position of Dpad
     * @param dy y-coordinate form the idle position of Dpad
     * @return a action, or unknown if the action is not clear enough
     */
    private fun getDirection(dx: Int, dy: Int): Action {
        Log.d(tag,"getDirection: dx: $dx dy: $dy")
        if (isClick(dx, dy)) {
            Log.d(tag,"getDirection: isClick: Action.CENTER")
            return CENTER
        }
        if (dx == 0) {
            return if (dy > 0) {
                DOWN
            } else {
                UP
            }
        }
        if (dy == 0) {
            return if (dx > 0) {
                RIGHT
            } else {
                LEFT
            }
        }
        val ratioX = dy.toFloat() / dx.toFloat()
        val ratioY = dx.toFloat() / dy.toFloat()
        if (abs(ratioX) < TAN_DIRECTION) {
            return if (dx > 0) {
                RIGHT
            } else {
                LEFT
            }
        }
        return if (abs(ratioY) < TAN_DIRECTION) {
            if (dy > 0) {
                DOWN
            } else {
                UP
            }
        } else {
            Log.d(tag,"getDirection: else: Action.CENTER")
            CENTER
        }
    }

    /**
     * Sends a DPad event if the Dpad is in the right position.
     *
     * @param move the action in witch the event should be sent.
     * @param pressed `true` if touch just begun.
     * @param feedback `true` if click sound should be played.
     */
    @Suppress("DEPRECATION")
    private fun sendEvent(
        move: Action?, pressed: Boolean,
        feedback: Boolean
    ) {
        if (listener != null) {
            when (move) {
                CENTER, UP, DOWN, LEFT, RIGHT -> {
                    if (feedback) {
                        if (pressed) {
                            listener!!.onDpadClick(move.gpKey, pressed)
                        } else {
                            val vibrator: Vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                            if (Build.VERSION.SDK_INT >= 26) {
                                vibrator.vibrate(VibrationEffect.createOneShot(resources.getInteger(
                                    R.integer.dpad_drag_timeout
                                ).toLong(),50))
                            } else {
                                vibrator.vibrate(
                                    resources.getInteger(
                                        R.integer.dpad_drag_timeout
                                    ).toLong()
                                )
                            }
                        }
                        playSound()
                    }
                    else {
                        if (pressed) {
                            listener!!.onDpadClick(move.gpKey, pressed)
                        }
                    }
                }
                else -> {

                }
            }
        }
    }

    /**
     * Actions performed when the user click on the Dpad.
     */
    private fun onDpadAction(action: Action, pressed: Boolean, longpress: Boolean) {

        if (pressed) {
            setImageClickedTo(IDLE)

            if (dPadAction == action) {
                Log.d(tag,"dPadAction == action")
            }

            if (listener != null) {
                if (longpress) {
                    when (action) {
                        LEFT, RIGHT, UP, DOWN -> {
                            // ToDo implement repeater
                            listener!!.onDpadClick(action.gpKey, pressed)
                        }
                        else -> {
                            listener!!.onDpadLongClick(action.gpKey, pressed)
                        }
                    }
                } else {
                    listener!!.onDpadClick(action.gpKey, pressed)
                }
            }
        }
        else {
            dPadAction = action
            setImageClickedTo(action)
            vibrate()
            /*when (action) {
                Action.LEFT, Action.RIGHT, Action.UP, Action.DOWN -> {
                    Log.d(tag,"onDpadAction: no haptic feedback: repeater Action")
                }
                else -> {
                    vibrate()
                }
            }

             */
        }
    }

    /**
     * Plays a sound when sending a key.
     */
    private fun playSound() {
        playSoundEffect(SoundEffectConstants.CLICK)
    }

    private fun setImageClickedTo(action: Action) {
        when (action) {
            UP -> {
                super.setImageResource(R.drawable.ic_dpad_up)
            }
            DOWN -> {
                super.setImageResource(R.drawable.ic_dpad_down)
            }
            LEFT -> {
                super.setImageResource(R.drawable.ic_dpad_left)
            }
            RIGHT -> {
                super.setImageResource(R.drawable.ic_dpad_right)
            }
            CENTER -> {
                super.setImageResource(R.drawable.ic_dpad_center)
            }
            else -> {
                super.setImageResource(R.drawable.ic_dpad)
            }
        }
    }

    private fun getAction(x: Int, y: Int) : Action {
        when{
            isEventInsideOkArea(x, y) -> {
                return CENTER
            }

            isEventInsideRightArea(x, y) -> {
                return RIGHT
            }

            isEventInsideLeftArea(x, y) -> {
                return LEFT
            }

            isEventInsideUpArea(x, y) -> {
                return UP
            }

            isEventInsideDownArea(x, y) -> {
                return DOWN
            }
        }
        return IDLE
    }

    override fun onDraw(canvas: Canvas) {
        drawable.setBounds(
            0,
            0,
            width,
            height
        )
        drawable.draw(canvas)
        canvas.translate(offsetX.toFloat(), offsetY.toFloat())
    }

    override fun onTimeout() {
        Log.d(tag,"onTimeout()")
        when (dPadAction) {
            LEFT, RIGHT, UP, DOWN -> {
                Log.d(tag,"onTimeout: no haptic feedback: repeater")
                //ToDo tread
                repeatTimer.start()
                sendEvent(dPadAction, pressed = true, feedback = false)
            }
            else -> {
                vibrate()
            }
        }
    }

    override fun onRepeaterTimeout() {
        sendEvent(dPadAction, pressed = true, feedback = false)
        if (keyHold) {
            repeatTimer.start()
        }
    }

    companion object {
        /**
         * Tangent of the angle used to detect a action.
         *
         *
         * The angle should be less that 45 degree. Pre-calculated for performance.
         */
        private val TAN_DIRECTION = tan(Math.PI / 4)
        enum class Action(val isMove: Boolean, val gpKey: String) {
            /**
             * @hide
             */

            IDLE(false, "0"),
            CENTER(true, "352"),
            RIGHT(true, "106"),
            LEFT(true, "105"),
            UP(true, "103"),
            DOWN(true, "108"),
        }

    }

    init {
        val a = context.obtainStyledAttributes(
            attrs,
            R.styleable.SoftDpad
        )
        try {
            radiusPercent = a.getFloat(R.styleable.SoftDpad_radius_percent, 100.0f)
            radiusPercentOk = a.getFloat(
                R.styleable.SoftDpad_radius_percent_ok,
                20.0f
            )
            radiusPercentIgnore = a.getFloat(
                R.styleable.SoftDpad_radius_percent_ignore_touch, radiusPercent
            )
            check(radiusPercentIgnore >= radiusPercent) { "Ignored area smaller than touchable area" }
        } finally {
            a.recycle()
        }
        initialize()
    }
}
