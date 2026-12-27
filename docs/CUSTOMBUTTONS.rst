CUSTOM BUTTONS
==============

Custom buttons run Lua code in the player. You can set different actions for a tap and a long press.

The player loads the bundled ``mpvkt.lua`` module for your buttons. Enter the action directly in the button editor. For example, to skip forward ten seconds and display a message, use::

    mpvkt.seek_by_with_text(10, "+10 s")

Lua interface
-------------

``mpvkt.show_text(text)``
    Display a message on the player.

``mpvkt.hide_ui()``
    Hide the player UI.

``mpvkt.show_ui()``
    Show the player UI.

``mpvkt.toggle_ui()``
    Toggle the visibility of the player UI.

``mpvkt.show_subtitle_settings()``
    Show the subtitle settings sheet.

``mpvkt.show_subtitle_delay()``
    Show the subtitle delay sheet.

``mpvkt.show_audio_delay()``
    Show the audio delay sheet.

``mpvkt.show_video_filters()``
    Show the video filters sheet.

``mpvkt.set_button_title(text)``
    Change the title for the primary custom button.

``mpvkt.reset_button_title()``
    Reset the title for the primary custom button.

``mpvkt.show_button()``
    Show the primary custom button.

``mpvkt.hide_button()``
    Hide the primary custom button.

``mpvkt.toggle_button()``
    Toggle the visibility of the primary custom button.

``mpvkt.seek_by(value)``
    Seek by the specified number of seconds.

``mpvkt.seek_to(value)``
    Seek to the specified position in seconds.

``mpvkt.seek_by_with_text(value, text)``
    Seek by the specified number of seconds and display the given text.

``mpvkt.seek_to_with_text(value, text)``
    Seek to the specified position in seconds and display the given text.

``mpvkt.hide_software_keyboard()``
    Hide the software keyboard.

``mpvkt.show_software_keyboard()``
    Show the software keyboard.

``mpvkt.toggle_software_keyboard()``
    Toggle the visibility of the software keyboard.

Call a custom button from key input or from Lua
-----------------------------------------------

Custom buttons can be called from key inputs or from other Lua scripts, if so desired. This is done through ``script-message`` with the message ``call_button_<id>`` for normal press and ``call_button_<id>_long`` for long press, where ``<id>`` is the id for the button (shown in top right when editing a button).

Example: ``a script-message call_button_1`` will call the button of id 1 when ``a`` is pressed, if added to ``input.conf``. Bind ``b script-message call_button_1_long`` to invoke its long-press action with ``b``.
