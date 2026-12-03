"""DropGram plugin engine entry point. Called once from ApplicationLoaderImpl."""
from java import jclass

_Log = jclass("android.util.Log")


def init():
    _Log.i("DropPlugins", "starting engine")
    from drop_plugins import engine
    engine.start()
    _Log.i("DropPlugins", engine.engine_info())
