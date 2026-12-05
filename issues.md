# ISSUES with App


- Thumbnail files that are too big will cause the app to crash (add filter/verification)

```
2026-11-21 17:49:44.611 10860-10860 AndroidRuntime          org.setu.baristafinder               E  FATAL EXCEPTION: main
                                                                                                    Process: org.setu.baristafinder, PID: 10860
                                                                                                    java.lang.RuntimeException: Canvas: trying to draw too large(199756800bytes) bitmap.
                                                                                                    	at android.graphics.RecordingCanvas.throwIfCannotDraw(RecordingCanvas.java:267)
                                                                                                    	at android.graphics.BaseRecordingCanvas.drawBitmap(BaseRecordingCanvas.java:98)
                                                                                                    	at android.graphics.drawable.BitmapDrawable.draw(BitmapDrawable.java:561)
                                                                                                    	at android.widget.ImageView.onDraw(ImageView.java:1446)
                                                                                                    	at android.view.View.draw(View.java:25177)
                                                                                                    	at android.view.View.updateDisplayListIfDirty(View.java:24036)
                                                                                                    	at android.view.View.draw(View.java:24907)
                                                                                                    	at android.view.ViewGroup.drawChild(ViewGroup.java:4780)
                                                                                                    	at android.view.ViewGroup.dispatchDraw(ViewGroup.java:4538)
                                                                                                    	at android.view.View.updateDisplayListIfDirty(View.java:24022)
                                                                                                    	at android.view.View.draw(View.java:24907)
                                                                                                    	at android.view.ViewGroup.drawChild(ViewGroup.java:4780)
                                                                                                    	at android.view.ViewGroup.dispatchDraw(ViewGroup.java:4538)
                                                                                                    	at android.view.View.updateDisplayListIfDirty(View.java:24022)
                                                                                                    	at android.view.View.draw(View.java:24907)
                                                                                                    	at android.view.ViewGroup.drawChild(ViewGroup.java:4780)
                                                                                                    	at android.view.ViewGroup.dispatchDraw(ViewGroup.java:4538)
                                                                                                    	at android.view.View.updateDisplayListIfDirty(View.java:24022)
                                                                                                    	at android.view.View.draw(View.java:24907)
                                                                                                    	at android.view.ViewGroup.drawChild(ViewGroup.java:4780)
                                                                                                    	at android.view.ViewGroup.dispatchDraw(ViewGroup.java:4538)
                                                                                                    	at android.view.View.updateDisplayListIfDirty(View.java:24022)
                                                                                                    	at android.view.View.draw(View.java:24907)
                                                                                                    	at android.view.ViewGroup.drawChild(ViewGroup.java:4780)
                                                                                                    	at android.view.ViewGroup.dispatchDraw(ViewGroup.java:4538)
                                                                                                    	at android.view.View.updateDisplayListIfDirty(View.java:24022)
                                                                                                    	at android.view.View.draw(View.java:24907)
                                                                                                    	at android.view.ViewGroup.drawChild(ViewGroup.java:4780)
                                                                                                    	at android.view.ViewGroup.dispatchDraw(ViewGroup.java:4538)
                                                                                                    	at android.view.View.updateDisplayListIfDirty(View.java:24022)
                                                                                                    	at android.view.View.draw(View.java:24907)
                                                                                                    	at android.view.ViewGroup.drawChild(ViewGroup.java:4780)
                                                                                                    	at android.view.ViewGroup.dispatchDraw(ViewGroup.java:4538)
                                                                                                    	at com.android.internal.policy.DecorView.dispatchDraw(DecorView.java:1179)
                                                                                                    	at android.view.View.draw(View.java:25180)
                                                                                                    	at com.android.internal.policy.DecorView.draw(DecorView.java:1161)
                                                                                                    	at android.view.View.updateDisplayListIfDirty(View.java:24036)
                                                                                                    	at android.view.ThreadedRenderer.updateViewTreeDisplayList(ThreadedRenderer.java:768)
                                                                                                    	at android.view.ThreadedRenderer.updateRootDisplayList(ThreadedRenderer.java:774)
                                                                                                    	at android.view.ThreadedRenderer.draw(ThreadedRenderer.java:872)
                                                                                                    	at android.view.ViewRootImpl.draw(ViewRootImpl.java:6051)
                                                                                                    	at android.view.ViewRootImpl.performDraw(ViewRootImpl.java:5706)
                                                                                                    	at android.view.ViewRootImpl.performTraversals(ViewRootImpl.java:4795)
                                                                                                    	at android.view.ViewRootImpl.doTraversal(ViewRootImpl.java:3288)
                                                                                                    	at android.view.ViewRootImpl$TraversalRunnable.run(ViewRootImpl.java:11344)
                                                                                                    	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:1689)
                                                                                                    	at android.view.Choreographer$CallbackRecord.run(Choreographer.java:1698)
                                                                                                    	at android.view.Choreographer.doCallbacks(Choreographer.java:1153)
                                                                                                    	at android.view.Choreographer.doFrame(Choreographer.java:1079)
                                                                                                    	at android.view.Choreographer$FrameDisplayEventReceiver.run(Choreographer.java:1646)
                                                                                                    	at android.os.Handler.handleCallback(Handler.java:958)
                                                                                                    	at android.os.Handler.dispatchMessage(Handler.java:99)
                                                                                                    	at android.os.Looper.loopOnce(Looper.java:230)
                                                                                                    	at android.os.Looper.loop(Looper.java:319)
                                                                                                    	at android.app.ActivityThread.main(ActivityThread.java:8919)
                                                                                                    	at java.lang.reflect.Method.invoke(Native Method)
                                                                                                    	at com.android.internal.os.RuntimeInit$MethodAndArgsCaller.run(RuntimeInit.java:578)
                                                                                                    	at com.android.internal.os.ZygoteInit.main(ZygoteInit.java:1103)
2026-11-21 17:49:44.636 10860-10860 Process                 org.setu.baristafinder               I  Sending signal. PID: 10860 SIG: 9
---------------------------- PROCESS ENDED (10860) for package org.setu.baristafinder ----------------------------
```

- Adding bad coordinates will close the create menu before showing the message. It should stay open, or remember the edit fields' values.
- Nav bar / return buttons call startActivity every time, so a new instance of each Activity is stacked on the back stack instead of reusing the existing one (default "standard" launch mode).
    - Effects: extra memory per instance (MapListActivity's MapView is heavy), back button walks through every screen visited, older stacked copies can show stale data.
    - ListActivity's return button also starts a new MainActivity instead of calling finish().
    - Possible fixes: FLAG_ACTIVITY_REORDER_TO_FRONT on nav intents; or keep MainActivity as root (CLEAR_TOP | SINGLE_TOP to go home, finish() when switching screens / returning); or long-term, a single Activity with fragments for the bottom nav.
    - AddEditActivity is fine as a new instance, as long as it finish()es on save/cancel.
    - Check with: adb shell dumpsys activity activities | grep baristafinder
- Leaving AddEditActivity through the nav bar doesn't finish() it, so the open form stays on the back stack and can save stale data when Back returns to it. (Not an activity-result conflict: the image/map launchers only deliver to AddEditActivity, and the nav bar can't be used while a picker is open.)
    - Edit A -> nav to Saved -> delete A -> Back -> Save: store.update() returns false (A no longer exists) but the result is ignored, so it still shows "Mark updated" and the edits are silently lost.
    - Edit A -> nav to Saved -> open A again, change and save -> Back to the first form -> Save: the older values overwrite the newer save.
    - Possible fixes: finish() AddEditActivity when a nav item is used (optionally confirm discarding unsaved changes); check update()'s return value and show an error instead of "Mark updated"; reload the barista in onResume to detect deletion.
- Updating a barista has no try/catch (AddEditPresenter.doAddOrSave), unlike create. BaristaModel.validate() throws IllegalArgumentException, so an out-of-range latitude/longitude on an edit crashes the app. update()'s Boolean result is also ignored, so "Mark updated" is shown even when nothing was saved (see the back stack item above).
- The location picker ignores the coordinates currently in the form. AddEditPresenter.doSetLocation() only passes the barista's saved x/y from the store when editing, and nothing when adding (MapPickerPresenter then uses its default 52.245954, -7.139539). Picked or typed X/Y values are never sent.
    - Reopening the picker after picking a spot opens it back at the saved position (edit) or the default (add), not the spot just picked.
    - The "Selected location" marker starts on that opening point, and Confirm returns it immediately, so reopening the picker and pressing Confirm without tapping overwrites the picked X/Y with the saved/default coordinates.
    - Possible fix: the view passes the current X/Y field values to doSetLocation(); use them if they parse as valid numbers, otherwise fall back to the saved position, then the default.
- The list search is cleared whenever the list reloads: ListPresenter.loadBaristas() (onResume, after delete, after creating sample data) always shows findAll(), but the text stays in the search box, so the box and the list no longer match.
    - Possible fix: the presenter remembers the last search text and loadBaristas() reapplies it (or calls doSearch with the current text).
