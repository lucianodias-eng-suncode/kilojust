// TeaVM exports main(); register the offline cache after the app has started.
main();
if ('serviceWorker' in navigator) navigator.serviceWorker.register('sw.js');
