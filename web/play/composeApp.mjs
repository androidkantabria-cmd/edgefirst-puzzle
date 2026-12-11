
import { instantiate } from './composeApp.uninstantiated.mjs?v=15';


const exports = (await instantiate({
})).exports;

export const {
memory,
_initialize
} = exports


