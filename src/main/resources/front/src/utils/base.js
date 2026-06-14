const base = {
  get() {
    let url
    if (typeof window !== 'undefined' && window.location) {
      const loc = window.location
      url = loc.protocol + '//' + loc.host + '/springboot/'
    } else {
      url = 'http://localhost:8080/springboot/'
    }
    return {
      url,
      uploadUrl: url + 'file/upload',
      name: 'springboot',
    }
  }
}
export default base
