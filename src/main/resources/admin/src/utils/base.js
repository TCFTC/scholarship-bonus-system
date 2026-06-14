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
      name: 'springboot',
      frontUrl: url + 'front/index.html',
    }
  }
}
export default base
