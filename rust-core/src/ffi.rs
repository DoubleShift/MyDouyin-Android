use std::ffi::{CStr, CString};
use std::os::raw::c_char;

use serde_json::json;

use crate::server;

fn cstr_to_str<'a>(ptr: *const c_char) -> &'a str {
    if ptr.is_null() {
        return "";
    }
    unsafe { CStr::from_ptr(ptr) }.to_str().unwrap_or("")
}

#[no_mangle]
pub extern "C" fn mydouyin_core_start(
    files_dir: *const c_char,
    cache_dir: *const c_char,
) -> *mut c_char {
    let f_dir = cstr_to_str(files_dir);
    let c_dir = cstr_to_str(cache_dir);

    let payload = match server::start(f_dir, c_dir) {
        Ok((port, token)) => json!({
            "port": port,
            "token": token,
            "engine": "rust",
        }),
        Err(e) => json!({
            "port": 0,
            "token": "",
            "engine": "rust",
            "error": e,
        }),
    };
    CString::new(payload.to_string())
        .unwrap_or_else(|_| CString::new("{}").unwrap())
        .into_raw()
}

#[no_mangle]
pub extern "C" fn mydouyin_core_stop() {
    server::stop();
}

#[no_mangle]
pub extern "C" fn mydouyin_core_free_string(ptr: *mut c_char) {
    if !ptr.is_null() {
        unsafe {
            let _ = CString::from_raw(ptr);
        }
    }
}
