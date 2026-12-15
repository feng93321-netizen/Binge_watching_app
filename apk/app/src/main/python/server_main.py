import os
import sys
import threading
import traceback


def start(base_dir):
    os.environ["CUPFOX_BASE"] = str(base_dir)

    def log(msg):
        sys.stderr.write("[cupfox-flask] " + str(msg) + "\n")
        sys.stderr.flush()

    def run():
        try:
            log("run() start, CUPFOX_BASE=" + str(base_dir))
            import app as cupfox
            log("app module imported, calling app.run")
            cupfox.app.run(host="127.0.0.1", port=5000, debug=False, use_reloader=False, threaded=True)
            log("app.run returned")
        except Exception as e:
            log("run() failed: " + repr(e))
            log(traceback.format_exc())

    thread = threading.Thread(target=run, name="cupfox-flask", daemon=True)
    thread.start()
    return True
